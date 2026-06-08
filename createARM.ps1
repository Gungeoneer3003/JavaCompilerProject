param(
    [string] $MiniFile = 'src\main\resources\myBenchmarks\M5\armServerDemo.mini'
)

$ErrorActionPreference = 'Stop'

$root = (Resolve-Path $PSScriptRoot).Path
$classes = Join-Path $root 'target\classes'
$demoDir = Join-Path $root 'target\m5-arm-demo'
$antlrJar = Join-Path $env:USERPROFILE '.m2\repository\org\antlr\antlr4-runtime\4.13.2\antlr4-runtime-4.13.2.jar'
$jsonJar = Join-Path $env:USERPROFILE '.m2\repository\org\glassfish\javax.json\1.1.4\javax.json-1.1.4.jar'
$classpath = "$classes;$antlrJar;$jsonJar"

New-Item -ItemType Directory -Force -Path $classes | Out-Null
New-Item -ItemType Directory -Force -Path $demoDir | Out-Null

$sources = Get-ChildItem (Join-Path $root 'src\main\java') -Recurse -Filter '*.java' |
    Select-Object -ExpandProperty FullName

& javac --enable-preview --release 21 -cp $classpath -d $classes $sources
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

& java --enable-preview -cp $classpath MiniCompiler (Join-Path $root $MiniFile)
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

Copy-Item (Join-Path $root 'CFGOutput.s') (Join-Path $demoDir 'armServerDemo.s') -Force
Copy-Item (Join-Path $root 'src\main\resources\mini_runtime.c') (Join-Path $demoDir 'mini_runtime.c') -Force

@'
#Copy this folder to arm.csc.calpoly.edu
#Then run these commands there

clang armServerDemo.s mini_runtime.c -o armServerDemo
./armServerDemo

#Expected output
#42
'@ | Set-Content (Join-Path $demoDir 'RUN_ON_ARM_SERVER.txt')

Write-Host "Created $demoDir"
