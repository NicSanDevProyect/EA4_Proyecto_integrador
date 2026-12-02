<#
  Compila el proyecto y ejecuta las pruebas propias (sin JUnit ni otros frameworks).

  Uso:
    powershell -ExecutionPolicy Bypass -File scripts\test.ps1
#>
$raiz = Split-Path -Parent $PSScriptRoot
Set-Location $raiz

if (Test-Path out-test) { Remove-Item -Recurse -Force out-test }
New-Item -ItemType Directory out-test | Out-Null

$fuentes = Get-ChildItem -Recurse src, test -Filter *.java | ForEach-Object { $_.FullName }
javac --release 17 -encoding UTF-8 -d out-test $fuentes
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

java --enable-native-access=ALL-UNNAMED -cp "out-test;lib\*" co.edu.iudigital.tienda.PruebasDescuento
exit $LASTEXITCODE
