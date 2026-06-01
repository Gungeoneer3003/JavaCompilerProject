param(
    #Allow choosing stack or register
    [ValidateSet('stack', 'register')]
    [string] $Backend = 'register',

    # Enable sparse simple constant propagation.
    [switch] $SSCP,

    # Enable useless code elimination.
    [switch] $UCE,

    # Also test each benchmark's input.longer file when present.
    [switch] $IncludeLonger,

    # Maximum time allowed for each compiled benchmark executable.
    [int] $RunTimeoutSeconds = 15
)

$ErrorActionPreference = 'Stop'

function Read-YesNo {
    param([string] $Prompt)

    while ($true) {
        $answer = Read-Host "$Prompt [y/n]"

        switch ($answer.ToLower()) {
            'y' { return $true }
            'n' { return $false }
            default { Write-Host 'Please enter y or n.' }
        }
    }
}

if (-not $PSBoundParameters.ContainsKey('SSCP')) {
    $SSCP = Read-YesNo 'Enable SSCP'
}

if (-not $PSBoundParameters.ContainsKey('UCE')) {
    $UCE = Read-YesNo 'Enable UCE'
}

# -----------------------------------------------------------------------------
# Project paths and classpath setup
# -----------------------------------------------------------------------------
# This script is expected to live at the repo root.
# PSScriptRoot is the folder containing this script.
$root = (Resolve-Path $PSScriptRoot).Path
$benchRoot = Join-Path $root 'src\main\resources\benchmarks'
$runRoot = Join-Path $root 'target\benchmark-runs'
$classes = Join-Path $root 'target\classes'
$backendFlag = "-$Backend"
$optimizationFlags = @()
if ($SSCP) { $optimizationFlags += '-sscp' }
if ($UCE) { $optimizationFlags += '-uce' }

# Dependencies used by the Java compiler and MiniCompiler.
# These paths assume the dependencies already exist in your local Maven cache.
$antlrJar = Join-Path $env:USERPROFILE '.m2\repository\org\antlr\antlr4-runtime\4.13.2\antlr4-runtime-4.13.2.jar'
$jsonJar = Join-Path $env:USERPROFILE '.m2\repository\org\glassfish\javax.json\1.1.4\javax.json-1.1.4.jar'
$classpath = "$classes;$antlrJar;$jsonJar"

# Create output directories if they do not already exist.
New-Item -ItemType Directory -Force -Path $classes | Out-Null
New-Item -ItemType Directory -Force -Path $runRoot | Out-Null

# -----------------------------------------------------------------------------
# Helper functions
# -----------------------------------------------------------------------------
function Normalize-Text {
    param([string] $Text)

    # Make Windows and Unix line endings compare the same way.
    if ($null -eq $Text) { return '' }
    return $Text -replace "`r`n", "`n" -replace "`r", "`n"
}

function ConvertTo-CommandLine {
    param([string[]] $Arguments)

    # ProcessStartInfo.Arguments needs one command-line string, not an array.
    # Quote every argument so paths with spaces work.
    if ($null -eq $Arguments -or $Arguments.Count -eq 0) { return '' }
    return ($Arguments | ForEach-Object { '"' + ($_.Replace('"', '\"')) + '"' }) -join ' '
}

function Invoke-Tool {
    param(
        [string] $FileName,
        [string[]] $Arguments,
        [string] $WorkingDirectory = $root,
        [int] $TimeoutSeconds = 60,
        [string] $StandardInput = $null
    )

    # Runs an external tool and captures stdout/stderr.
    # Used for javac, java MiniCompiler, clang, and the generated executables.
    $psi = [System.Diagnostics.ProcessStartInfo]::new()
    $psi.FileName = $FileName
    $psi.Arguments = ConvertTo-CommandLine $Arguments
    $psi.WorkingDirectory = $WorkingDirectory
    $psi.UseShellExecute = $false
    $psi.RedirectStandardOutput = $true
    $psi.RedirectStandardError = $true
    $psi.RedirectStandardInput = ($null -ne $StandardInput)

    $proc = [System.Diagnostics.Process]::new()
    $proc.StartInfo = $psi
    [void] $proc.Start()

    if ($null -ne $StandardInput) {
        try {
            $proc.StandardInput.Write($StandardInput)
        } catch [System.IO.IOException] {
            # The child process can close stdin early if it exits quickly.
        } catch [System.ObjectDisposedException] {
            # Treat early stdin closure as process output/exit-code data.
        } finally {
            try { $proc.StandardInput.Close() } catch { }
        }
    }

    $stdoutTask = $proc.StandardOutput.ReadToEndAsync()
    $stderrTask = $proc.StandardError.ReadToEndAsync()

    $timedOut = -not $proc.WaitForExit($TimeoutSeconds * 1000)
    if ($timedOut) {
        try { $proc.Kill() } catch { }
        $proc.WaitForExit()
    }

    [pscustomobject]@{
        ExitCode = $proc.ExitCode
        TimedOut = $timedOut
        Stdout = $stdoutTask.Result
        Stderr = $stderrTask.Result
    }
}

function Add-Result {
    param(
        [string] $Benchmark,
        [string] $Case,
        [string] $Result,
        [string] $Detail = ''
    )

    # Keeps result objects consistent across compile, build, and run failures.
    $script:results.Add([pscustomobject]@{
        Benchmark = $Benchmark
        Case = $Case
        Result = $Result
        Detail = $Detail
    })
}

# -----------------------------------------------------------------------------
# 1. Compile all Java source files into target/classes
# -----------------------------------------------------------------------------
$sources = Get-ChildItem (Join-Path $root 'src\main\java') -Recurse -Filter '*.java' |
    Select-Object -ExpandProperty FullName

$javacArgs = @('-cp', $classpath, '-d', $classes) + $sources
$javac = Invoke-Tool -FileName 'javac' -Arguments $javacArgs

if ($javac.TimedOut -or $javac.ExitCode -ne 0) {
    Write-Error "javac failed with exit $($javac.ExitCode): $($javac.Stderr)$($javac.Stdout)"
}

# -----------------------------------------------------------------------------
# 2. Run each benchmark through MiniCompiler, clang, then the executable
# -----------------------------------------------------------------------------
$results = [System.Collections.Generic.List[object]]::new()
$benchmarks = Get-ChildItem $benchRoot -Directory |
    Sort-Object Name

foreach ($bench in $benchmarks) {
    $name = $bench.Name
    $mini = Get-ChildItem $bench.FullName -Filter '*.mini' | Select-Object -First 1
    $benchRunDir = Join-Path $runRoot $name
    New-Item -ItemType Directory -Force -Path $benchRunDir | Out-Null

    if ($null -eq $mini) {
        Add-Result $name '-' 'FAIL' 'No .mini file found'
        continue
    }

    # 2a. Compile benchmark .mini source to LLVM IR.
    # MiniCompiler writes CFGOutput.ll at the repo root.
    $compilerArgs = @('-cp', $classpath, 'MiniCompiler', $backendFlag) + $optimizationFlags + @($mini.FullName)
    $compile = Invoke-Tool -FileName 'java' -Arguments $compilerArgs
    [System.IO.File]::WriteAllText((Join-Path $benchRunDir 'compiler.stdout.txt'), $compile.Stdout)
    [System.IO.File]::WriteAllText((Join-Path $benchRunDir 'compiler.stderr.txt'), $compile.Stderr)

    $llvmPath = Join-Path $root 'CFGOutput.ll'
    if ($compile.TimedOut -or $compile.ExitCode -ne 0 -or -not (Test-Path $llvmPath)) {
        $detail = if ($compile.TimedOut) {
            'compiler timed out'
        } elseif ($compile.ExitCode -ne 0) {
            "compiler exit $($compile.ExitCode)"
        } else {
            'CFGOutput.ll was not produced'
        }
        Add-Result $name '-' 'FAIL' $detail
        continue
    }

    # Save a per-benchmark copy because CFGOutput.ll is overwritten each loop.
    Copy-Item -Path $llvmPath -Destination (Join-Path $benchRunDir "$name.ll") -Force

    # 2b. Use clang to link the generated LLVM IR with the mini runtime.
    $exe = Join-Path $benchRunDir "$name.exe"
    $runtime = Join-Path $root 'src\main\resources\mini_runtime.c'
    $clang = Invoke-Tool -FileName 'clang' -Arguments @($llvmPath, $runtime, '-o', $exe)
    [System.IO.File]::WriteAllText((Join-Path $benchRunDir 'clang.stdout.txt'), $clang.Stdout)
    [System.IO.File]::WriteAllText((Join-Path $benchRunDir 'clang.stderr.txt'), $clang.Stderr)

    if ($clang.TimedOut -or $clang.ExitCode -ne 0 -or -not (Test-Path $exe)) {
        $detail = if ($clang.TimedOut) {
            'clang timed out'
        } elseif ($clang.ExitCode -ne 0) {
            "clang exit $($clang.ExitCode)"
        } else {
            'exe was not produced'
        }
        Add-Result $name '-' 'FAIL' $detail
        continue
    }

    # 2c. Build the list of test cases for this benchmark.
    $cases = @(@{ Input = 'input'; Expected = 'output.expected' })
    if ($IncludeLonger) {
        $cases += @{ Input = 'input.longer'; Expected = 'output.longer.expected' }
    }

    foreach ($case in $cases) {
        $inputPath = Join-Path $bench.FullName $case.Input
        $expectedPath = Join-Path $bench.FullName $case.Expected

        if (-not (Test-Path $inputPath) -or -not (Test-Path $expectedPath)) {
            Add-Result $name $case.Input 'FAIL' 'Missing input or expected file'
            continue
        }

        # Run the benchmark executable with the input file as stdin.
        $inputText = [System.IO.File]::ReadAllText($inputPath)
        $run = Invoke-Tool -FileName $exe -Arguments @() -TimeoutSeconds $RunTimeoutSeconds -StandardInput $inputText

        # Save raw outputs to help debug failures.
        [System.IO.File]::WriteAllText((Join-Path $benchRunDir "$($case.Input).stdout.txt"), $run.Stdout)
        [System.IO.File]::WriteAllText((Join-Path $benchRunDir "$($case.Input).stderr.txt"), $run.Stderr)

        if ($run.TimedOut -or $run.ExitCode -ne 0) {
            $detail = if ($run.TimedOut) {
                "program timed out after $RunTimeoutSeconds seconds"
            } else {
                "program exit $($run.ExitCode)"
            }
            Add-Result $name $case.Input 'FAIL' $detail
            continue
        }

        # Compare actual stdout against the expected output, ignoring CRLF vs LF.
        $expected = [System.IO.File]::ReadAllText($expectedPath)
        if ((Normalize-Text $run.Stdout) -eq (Normalize-Text $expected)) {
            Add-Result $name $case.Input 'PASS'
        } else {
            Add-Result $name $case.Input 'FAIL' 'output mismatch'
        }
    }
}

# -----------------------------------------------------------------------------
# 3. Print a readable results table and summary
# -----------------------------------------------------------------------------
$results | Format-Table -AutoSize
$summary = $results | Group-Object Result | ForEach-Object { "$($_.Name)=$($_.Count)" }
"SUMMARY $($summary -join ' ')"
