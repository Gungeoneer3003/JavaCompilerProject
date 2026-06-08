param(
    [ValidateSet('register', 'stack', 'both')]
    [string] $Backend = 'both'
)

$ErrorActionPreference = 'Stop'

$root = (Resolve-Path $PSScriptRoot).Path
$classes = Join-Path $root 'target\classes'
$testRoot = Join-Path $root 'src\main\resources\myBenchmarks\M5'
$runRoot = Join-Path $root 'target\m5-arm-tests'
$antlrJar = Join-Path $env:USERPROFILE '.m2\repository\org\antlr\antlr4-runtime\4.13.2\antlr4-runtime-4.13.2.jar'
$jsonJar = Join-Path $env:USERPROFILE '.m2\repository\org\glassfish\javax.json\1.1.4\javax.json-1.1.4.jar'
$classpath = "$classes;$antlrJar;$jsonJar"

New-Item -ItemType Directory -Force -Path $classes | Out-Null
New-Item -ItemType Directory -Force -Path $runRoot | Out-Null

$sources = Get-ChildItem (Join-Path $root 'src\main\java') -Recurse -Filter '*.java' |
    Select-Object -ExpandProperty FullName

& javac --enable-preview --release 21 -cp $classpath -d $classes $sources
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

$backends = if ($Backend -eq 'both') { @('register', 'stack') } else { @($Backend) }
$tests = Get-ChildItem $testRoot -Filter '*.mini' | Sort-Object Name
$badPatterns = @('phi', 'unsupported', 'TODO')
$results = [System.Collections.Generic.List[object]]::new()

foreach ($backendName in $backends) {
    foreach ($test in $tests) {
        $backendFlag = "-$backendName"
        $caseName = "$($test.BaseName)-$backendName"
        $caseDir = Join-Path $runRoot $caseName
        New-Item -ItemType Directory -Force -Path $caseDir | Out-Null

        & java --enable-preview -cp $classpath MiniCompiler $backendFlag $test.FullName | Out-File (Join-Path $caseDir 'compiler.out.txt')
        if ($LASTEXITCODE -ne 0) {
            $results.Add([pscustomobject]@{ Test = $test.Name; Backend = $backendName; Result = 'FAIL'; Detail = 'compiler failed' })
            continue
        }

        Copy-Item (Join-Path $root 'CFGOutput.s') (Join-Path $caseDir "$($test.BaseName).s") -Force
        Copy-Item (Join-Path $root 'CFGOutput.ll') (Join-Path $caseDir "$($test.BaseName).ll") -Force

        $asm = Get-Content (Join-Path $caseDir "$($test.BaseName).s") -Raw
        $bad = $badPatterns | Where-Object { $asm -match $_ }

        if ($bad.Count -gt 0) {
            $results.Add([pscustomobject]@{ Test = $test.Name; Backend = $backendName; Result = 'FAIL'; Detail = "bad marker: $($bad -join ',')" })
        }
        else {
            $results.Add([pscustomobject]@{ Test = $test.Name; Backend = $backendName; Result = 'PASS'; Detail = '' })
        }
    }
}

$results | Format-Table -AutoSize

if (($results | Where-Object Result -eq 'FAIL').Count -gt 0) {
    exit 1
}
