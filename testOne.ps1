param(
    # Path to the .mini file you want to test.
    [string] $MiniFile = '',

    # Choose which backend to use: stack or register.
    [ValidateSet('stack', 'register')]
    [string] $Backend = 'register',

    # Enable sparse simple constant propagation.
    [switch] $SSCP,

    # Enable useless code elimination.
    [switch] $UCE,

    # Optional input file for programs that call read.
    [string] $InputFile = ''
)

$ErrorActionPreference = 'Stop'

function Resolve-AbsoluteTestPath {
    param(
        [string] $PathValue,
        [string] $Prompt
    )

    if ([string]::IsNullOrWhiteSpace($PathValue)) {
        $PathValue = Read-Host $Prompt
    }

    if (-not [System.IO.Path]::IsPathRooted($PathValue)) {
        throw 'Please provide an absolute path'
    }

    return (Resolve-Path -LiteralPath $PathValue).Path
}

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

$root = (Resolve-Path $PSScriptRoot).Path
$miniPath = Resolve-AbsoluteTestPath $MiniFile 'Absolute path to the .mini test file'
$classes = Join-Path $root 'target\classes'
$runtime = Join-Path $root 'src\main\resources\mini_runtime.c'
$llvmOutput = Join-Path $root 'CFGOutput.ll'
$exeOutput = Join-Path $root 'target\one-test.exe'

$antlrJar = Join-Path $env:USERPROFILE '.m2\repository\org\antlr\antlr4-runtime\4.13.2\antlr4-runtime-4.13.2.jar'
$jsonJar = Join-Path $env:USERPROFILE '.m2\repository\org\glassfish\javax.json\1.1.4\javax.json-1.1.4.jar'
$classpath = "$classes;$antlrJar;$jsonJar"
$backendFlag = "-$Backend"
$optimizationFlags = @()
if ($SSCP) { $optimizationFlags += '-sscp' }
if ($UCE) { $optimizationFlags += '-uce' }

New-Item -ItemType Directory -Force -Path $classes | Out-Null
New-Item -ItemType Directory -Force -Path (Join-Path $root 'target') | Out-Null

$sources = Get-ChildItem (Join-Path $root 'src\main\java') -Recurse -Filter '*.java' |
    Select-Object -ExpandProperty FullName
$null = javac --enable-preview --release 21 -cp $classpath -d $classes $sources
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

Write-Host "Using test file: $miniPath"

$compilerArgs = @('--enable-preview', '-cp', $classpath, 'MiniCompiler', $backendFlag) + $optimizationFlags + @($miniPath)
$null = & java @compilerArgs
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

$null = clang $llvmOutput $runtime -o $exeOutput -w
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

echo "Done, now running the program:"
if ($InputFile -ne '') {
    Get-Content $InputFile | & $exeOutput
}
else {
    & $exeOutput
}

$programExit = $LASTEXITCODE
exit $programExit
