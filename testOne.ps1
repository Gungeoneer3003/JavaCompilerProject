param(
    # Path to the .mini file you want to test.
    [Parameter(Mandatory = $true)]
    [string] $MiniFile,

    # Choose which backend to use: stack or register.
    [ValidateSet('stack', 'register')]
    [string] $Backend = 'register',

    # Optional input file for programs that call read.
    [string] $InputFile = ''
)

$ErrorActionPreference = 'Stop'

$root = (Resolve-Path $PSScriptRoot).Path
$classes = Join-Path $root 'target\classes'
$runtime = Join-Path $root 'src\main\resources\mini_runtime.c'
$llvmOutput = Join-Path $root 'CFGOutput.ll'
$exeOutput = Join-Path $root 'target\one-test.exe'

$antlrJar = Join-Path $env:USERPROFILE '.m2\repository\org\antlr\antlr4-runtime\4.13.2\antlr4-runtime-4.13.2.jar'
$jsonJar = Join-Path $env:USERPROFILE '.m2\repository\org\glassfish\javax.json\1.1.4\javax.json-1.1.4.jar'
$classpath = "$classes;$antlrJar;$jsonJar"
$backendFlag = "-$Backend"

New-Item -ItemType Directory -Force -Path $classes | Out-Null
New-Item -ItemType Directory -Force -Path (Join-Path $root 'target') | Out-Null

$sources = Get-ChildItem (Join-Path $root 'src\main\java') -Recurse -Filter '*.java' |
    Select-Object -ExpandProperty FullName
$null = javac -cp $classpath -d $classes $sources
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

$null = java -cp $classpath MiniCompiler $backendFlag $MiniFile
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
