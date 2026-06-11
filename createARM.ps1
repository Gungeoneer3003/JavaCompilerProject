param(
    [string] $MiniFile = '',

    [switch] $RegAlloc,

    [switch] $NoRegAlloc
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

if ($PSBoundParameters.ContainsKey('RegAlloc') -and $PSBoundParameters.ContainsKey('NoRegAlloc')) {
    throw 'Use either -RegAlloc or -NoRegAlloc, not both.'
}

if (-not $PSBoundParameters.ContainsKey('RegAlloc') -and -not $PSBoundParameters.ContainsKey('NoRegAlloc')) {
    $RegAlloc = Read-YesNo 'Enable ARM register allocation'
    $NoRegAlloc = -not $RegAlloc
}

$root = (Resolve-Path $PSScriptRoot).Path
$miniPath = Resolve-AbsoluteTestPath $MiniFile 'Absolute path to the .mini test file'
$miniName = [System.IO.Path]::GetFileNameWithoutExtension($miniPath)
$asmName = if ($NoRegAlloc) { "${miniName}NRA.s" } else { "$miniName.s" }
$exeName = $miniName
$classes = Join-Path $root 'target\classes'
$demoDir = Join-Path $root 'target\armDemo'
$antlrJar = Join-Path $env:USERPROFILE '.m2\repository\org\antlr\antlr4-runtime\4.13.2\antlr4-runtime-4.13.2.jar'
$jsonJar = Join-Path $env:USERPROFILE '.m2\repository\org\glassfish\javax.json\1.1.4\javax.json-1.1.4.jar'
$classpath = "$classes;$antlrJar;$jsonJar"

New-Item -ItemType Directory -Force -Path $classes | Out-Null
New-Item -ItemType Directory -Force -Path $demoDir | Out-Null

$sources = Get-ChildItem (Join-Path $root 'src\main\java') -Recurse -Filter '*.java' |
    Select-Object -ExpandProperty FullName

& javac --enable-preview --release 21 -cp $classpath -d $classes $sources
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

Write-Host "Using test file: $miniPath"
Write-Host "ARM register allocation: $(if ($NoRegAlloc) { 'disabled' } else { 'enabled' })"

$compilerArgs = @()
if ($NoRegAlloc) {
    $compilerArgs += '-no-regalloc'
}
$compilerArgs += $miniPath

& java --enable-preview -cp $classpath MiniCompiler @compilerArgs
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

Copy-Item (Join-Path $root 'CFGOutput.s') (Join-Path $demoDir $asmName) -Force
Copy-Item (Join-Path $root 'src\main\resources\mini_runtime.c') (Join-Path $demoDir 'miniRuntime.c') -Force

Write-Host "Created $demoDir"
Write-Host "Assembly: $(Join-Path $demoDir $asmName)"
Write-Host "Runtime: $(Join-Path $demoDir 'miniRuntime.c')"
