param(
    [ValidateSet('register', 'stack', 'both')]
    [string] $Backend = 'register',

    [switch] $NoRegAlloc,

    [switch] $SSCP,

    [switch] $UCE,

    [switch] $NoOptimizationPrompts,

    [switch] $IncludeLonger,


    [switch] $GenerateOnly,

    [int] $RunTimeoutSeconds = 15
)

$ErrorActionPreference = 'Stop'

function Get-ProjectRoot {
    # IntelliJ terminals usually start in the project root. Prefer that when it
    # looks like a Maven/Java project; otherwise fall back to the script folder.
    $current = (Get-Location).Path
    if ((Test-Path (Join-Path $current 'pom.xml')) -or (Test-Path (Join-PathParts $current @('src', 'main', 'java')))) {
        return $current
    }

    if (-not [string]::IsNullOrWhiteSpace($PSScriptRoot)) {
        return (Resolve-Path -LiteralPath $PSScriptRoot).Path
    }

    return $current
}

function Join-PathParts {
    param(
        [string] $BasePath,
        [string[]] $Parts
    )

    $path = $BasePath
    foreach ($part in $Parts) {
        $path = Join-Path $path $part
    }
    return $path
}

function Get-HomeDirectory {
    if (-not [string]::IsNullOrWhiteSpace($env:USERPROFILE)) {
        return $env:USERPROFILE
    }

    if (-not [string]::IsNullOrWhiteSpace($env:HOME)) {
        return $env:HOME
    }

    return [System.Environment]::GetFolderPath([System.Environment+SpecialFolder]::UserProfile)
}

function Invoke-Tool {
    param(
        [string] $FileName,
        [string[]] $Arguments = @(),
        [string] $WorkingDirectory = '',
        [int] $TimeoutSeconds = 60,
        [string] $StandardInput = $null
    )

    if ([string]::IsNullOrWhiteSpace($WorkingDirectory)) {
        $WorkingDirectory = $script:root
    }

    $psi = [System.Diagnostics.ProcessStartInfo]::new()
    $psi.FileName = $FileName
    $psi.WorkingDirectory = $WorkingDirectory
    $psi.UseShellExecute = $false
    $psi.RedirectStandardOutput = $true
    $psi.RedirectStandardError = $true
    $psi.RedirectStandardInput = ($null -ne $StandardInput)

    # PowerShell 7 / .NET Core supports ArgumentList and avoids shell-quoting
    # bugs with spaces in paths. Fall back for older Windows PowerShell.
    if ($null -ne $psi.ArgumentList) {
        foreach ($arg in $Arguments) {
            [void] $psi.ArgumentList.Add($arg)
        }
    } else {
        $psi.Arguments = ($Arguments | ForEach-Object {
            if ($null -eq $_) { '""' } else { '"' + ($_ -replace '"', '\"') + '"' }
        }) -join ' '
    }

    $proc = [System.Diagnostics.Process]::new()
    $proc.StartInfo = $psi

    try {
        [void] $proc.Start()
    } catch {
        throw "Failed to start '$FileName'. Make sure it is installed and available in this IntelliJ terminal PATH. Details: $($_.Exception.Message)"
    }

    if ($null -ne $StandardInput) {
        try {
            $proc.StandardInput.Write($StandardInput)
        } catch [System.IO.IOException] {
        } catch [System.ObjectDisposedException] {
        } finally {
            try { $proc.StandardInput.Close() } catch { }
        }
    }

    $stdoutTask = $proc.StandardOutput.ReadToEndAsync()
    $stderrTask = $proc.StandardError.ReadToEndAsync()

    $timedOut = -not $proc.WaitForExit($TimeoutSeconds * 1000)
    if ($timedOut) {
        try { $proc.Kill() } catch { }
        try { $proc.WaitForExit() } catch { }
    }

    [pscustomobject]@{
        ExitCode = if ($timedOut) { -1 } else { $proc.ExitCode }
        TimedOut = $timedOut
        Stdout = $stdoutTask.Result
        Stderr = $stderrTask.Result
    }
}

function Normalize-Text {
    param([string] $Text)

    if ($null -eq $Text) { return '' }
    return ($Text -replace "`r`n", "`n" -replace "`r", "`n").TrimEnd()
}

function Add-Result {
    param(
        [string] $Benchmark,
        [string] $BackendName,
        [string] $Case,
        [string] $Result,
        [string] $Detail = ''
    )

    $script:results.Add([pscustomobject]@{
        Benchmark = $Benchmark
        Backend = $BackendName
        Case = $Case
        Result = $Result
        Detail = $Detail
    })
}

function Read-YesNo {
    param(
        [string] $Question,
        [bool] $Default = $false
    )

    $suffix = if ($Default) { '[Y/n]' } else { '[y/N]' }
    while ($true) {
        $answer = Read-Host "$Question $suffix"

        if ([string]::IsNullOrWhiteSpace($answer)) {
            return $Default
        }

        switch ($answer.Trim().ToLowerInvariant()) {
            { $_ -in @('y', 'yes') } { return $true }
            { $_ -in @('n', 'no') } { return $false }
            default { Write-Host "Please answer y or n." }
        }
    }
}

function Enable-OptimizationPrompts {
    return (-not $NoOptimizationPrompts) -and (-not [Console]::IsInputRedirected)
}

$root = Get-ProjectRoot
$homeDir = Get-HomeDirectory
$benchRoot = Join-PathParts $root @('src', 'main', 'resources', 'benchmarks')
$runRoot = Join-PathParts $root @('target', 'arm-benchmark-runs')
$classes = Join-PathParts $root @('target', 'classes')
$runtime = Join-PathParts $root @('src', 'main', 'resources', 'mini_runtime.c')
$antlrJar = Join-PathParts $homeDir @('.m2', 'repository', 'org', 'antlr', 'antlr4-runtime', '4.13.2', 'antlr4-runtime-4.13.2.jar')
$jsonJar = Join-PathParts $homeDir @('.m2', 'repository', 'org', 'glassfish', 'javax.json', '1.1.4', 'javax.json-1.1.4.jar')
$pathSep = [System.IO.Path]::PathSeparator
$classpath = @($classes, $antlrJar, $jsonJar) -join $pathSep

# Defaults for the intended local setup:
# Windows can generate ARM assembly; WSL can compile and run it through QEMU.
$gcc = if ($IsWindows) { 'gcc' } else { 'aarch64-linux-gnu-gcc' }
$runWith = if ($IsWindows) { '' } else { 'qemu-aarch64' }
$runnerSysroot = if ($IsWindows) { '' } else { '/usr/aarch64-linux-gnu' }

foreach ($requiredPath in @(
    (Join-PathParts $root @('src', 'main', 'java')),
    $benchRoot,
    $runtime,
    $antlrJar,
    $jsonJar
)) {
    if (-not (Test-Path -LiteralPath $requiredPath)) {
        throw "Required path not found: $requiredPath`nRun this from the project root in the IntelliJ terminal, or pass -ProjectRoot <path>."
    }
}

New-Item -ItemType Directory -Force -Path $classes | Out-Null
New-Item -ItemType Directory -Force -Path $runRoot | Out-Null

$sources = Get-ChildItem (Join-PathParts $root @('src', 'main', 'java')) -Recurse -Filter '*.java' |
    Select-Object -ExpandProperty FullName

if ($sources.Count -eq 0) {
    throw "No Java source files found under $(Join-PathParts $root @('src', 'main', 'java'))."
}

Write-Host "Project root: $root"

if (Enable-OptimizationPrompts) {
    if (-not $PSBoundParameters.ContainsKey('SSCP')) {
        $SSCP = [System.Management.Automation.SwitchParameter]::new((Read-YesNo 'Enable SSCP optimization?'))
    }

    if (-not $PSBoundParameters.ContainsKey('UCE')) {
        $UCE = [System.Management.Automation.SwitchParameter]::new((Read-YesNo 'Enable UCE optimization?'))
    }

    Write-Host "Optimizations: SSCP=$(if ($SSCP) { 'on' } else { 'off' }), UCE=$(if ($UCE) { 'on' } else { 'off' })"
}

Write-Host "Compiling Java sources..."

$javacArgs = @('--enable-preview', '--release', '21', '-cp', $classpath, '-d', $classes) + $sources
$javac = Invoke-Tool -FileName 'javac' -Arguments $javacArgs
if ($javac.TimedOut -or $javac.ExitCode -ne 0) {
    throw "javac failed with exit $($javac.ExitCode):`n$($javac.Stderr)$($javac.Stdout)"
}

$backends = if ($Backend -eq 'both') { @('register', 'stack') } else { @($Backend) }
$optimizationFlags = @()
if ($SSCP) { $optimizationFlags += '-sscp' }
if ($UCE) { $optimizationFlags += '-uce' }
if ($NoRegAlloc) { $optimizationFlags += '-no-regalloc' }

$results = [System.Collections.Generic.List[object]]::new()
$benchmarks = Get-ChildItem $benchRoot -Directory | Sort-Object Name

foreach ($backendName in $backends) {
    foreach ($bench in $benchmarks) {
        $name = $bench.Name
        Write-Host "Running benchmark '$name' with backend '$backendName'..."

        $mini = Get-ChildItem $bench.FullName -Filter '*.mini' | Select-Object -First 1
        $benchRunDir = Join-Path $runRoot "$name-$backendName"
        New-Item -ItemType Directory -Force -Path $benchRunDir | Out-Null

        if ($null -eq $mini) {
            Add-Result $name $backendName '-' 'FAIL' 'No .mini file found'
            continue
        }

        $compilerArgs = @('--enable-preview', '-cp', $classpath, 'MiniCompiler', "-$backendName") + $optimizationFlags + @($mini.FullName)
        $compile = Invoke-Tool -FileName 'java' -Arguments $compilerArgs
        [System.IO.File]::WriteAllText((Join-Path $benchRunDir 'compiler.stdout.txt'), $compile.Stdout)
        [System.IO.File]::WriteAllText((Join-Path $benchRunDir 'compiler.stderr.txt'), $compile.Stderr)

        $asmPath = Join-Path $root 'CFGOutput.s'
        if ($compile.TimedOut -or $compile.ExitCode -ne 0 -or -not (Test-Path $asmPath)) {
            $detail = if ($compile.TimedOut) {
                'compiler timed out'
            } elseif ($compile.ExitCode -ne 0) {
                "compiler exit $($compile.ExitCode)"
            } else {
                'CFGOutput.s was not produced'
            }
            Add-Result $name $backendName '-' 'FAIL' $detail
            continue
        }

        $savedAsm = Join-Path $benchRunDir "$name.s"
        Copy-Item -Path $asmPath -Destination $savedAsm -Force
        Copy-Item -Path $runtime -Destination (Join-Path $benchRunDir 'mini_runtime.c') -Force

        if ($GenerateOnly) {
            Add-Result $name $backendName '-' 'PASS' 'generated ARM assembly'
            continue
        }

        $exe = Join-Path $benchRunDir $name
        if ($IsWindows) {
            $exe = "$exe.exe"
        }

        $gccResult = Invoke-Tool -FileName $gcc -Arguments @($savedAsm, $runtime, '-o', $exe)
        [System.IO.File]::WriteAllText((Join-Path $benchRunDir 'gcc.stdout.txt'), $gccResult.Stdout)
        [System.IO.File]::WriteAllText((Join-Path $benchRunDir 'gcc.stderr.txt'), $gccResult.Stderr)

        if ($gccResult.TimedOut -or $gccResult.ExitCode -ne 0 -or -not (Test-Path $exe)) {
            $detail = if ($gccResult.TimedOut) {
                'gcc timed out'
            } elseif ($gccResult.ExitCode -ne 0) {
                "gcc exit $($gccResult.ExitCode)"
            } else {
                'executable was not produced'
            }
            Add-Result $name $backendName '-' 'FAIL' $detail
            continue
        }

        $cases = @(@{ Input = 'input'; Expected = 'output.expected' })
        if ($IncludeLonger) {
            $cases += @{ Input = 'input.longer'; Expected = 'output.longer.expected' }
        }

        foreach ($case in $cases) {
            $inputPath = Join-Path $bench.FullName $case.Input
            $expectedPath = Join-Path $bench.FullName $case.Expected

            if (-not (Test-Path $inputPath) -or -not (Test-Path $expectedPath)) {
                Add-Result $name $backendName $case.Input 'FAIL' 'Missing input or expected file'
                continue
            }

            $inputText = [System.IO.File]::ReadAllText($inputPath)
            if ([string]::IsNullOrWhiteSpace($runWith)) {
                $runFile = $exe
                $runArgs = @()
            } else {
                $runFile = $runWith
                $runArgs = @()
                if (-not [string]::IsNullOrWhiteSpace($runnerSysroot)) {
                    $runArgs += @('-L', $runnerSysroot)
                }
                $runArgs += $exe
            }
            $run = Invoke-Tool -FileName $runFile -Arguments $runArgs -TimeoutSeconds $RunTimeoutSeconds -StandardInput $inputText
            [System.IO.File]::WriteAllText((Join-Path $benchRunDir "$($case.Input).stdout.txt"), $run.Stdout)
            [System.IO.File]::WriteAllText((Join-Path $benchRunDir "$($case.Input).stderr.txt"), $run.Stderr)

            if ($run.TimedOut -or $run.ExitCode -ne 0) {
                $detail = if ($run.TimedOut) {
                    "program timed out after $RunTimeoutSeconds seconds"
                } else {
                    "program exit $($run.ExitCode)"
                }
                Add-Result $name $backendName $case.Input 'FAIL' $detail
                continue
            }

            $expected = [System.IO.File]::ReadAllText($expectedPath)
            if ((Normalize-Text $run.Stdout) -eq (Normalize-Text $expected)) {
                Add-Result $name $backendName $case.Input 'PASS'
            } else {
                Add-Result $name $backendName $case.Input 'FAIL' 'output mismatch'
            }
        }
    }
}

$results | Format-Table -AutoSize
$summary = $results | Group-Object Result | ForEach-Object { "$($_.Name)=$($_.Count)" }
"SUMMARY $($summary -join ' ')"
