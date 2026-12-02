<#
  Compila y ejecuta la aplicación usando solo el JDK (sin herramientas de construcción).

  Uso (desde cualquier carpeta):
    powershell -ExecutionPolicy Bypass -File scripts\run.ps1
    powershell -ExecutionPolicy Bypass -File scripts\run.ps1 -Url "jdbc:sqlite:C:/carpeta/inexistente/x.db"
    powershell -ExecutionPolicy Bypass -File scripts\run.ps1 -SinDriver

  -Url        URL JDBC alternativa (sirve para probar el error de conexión).
  -SinDriver  Omite el .jar de lib/ para probar el error ClassNotFoundException.
#>
param(
    [string]$Url = "",
    [switch]$SinDriver
)

$raiz = Split-Path -Parent $PSScriptRoot
Set-Location $raiz

if (Test-Path out) { Remove-Item -Recurse -Force out }
New-Item -ItemType Directory out | Out-Null

$fuentes = Get-ChildItem -Recurse src -Filter *.java | ForEach-Object { $_.FullName }
javac --release 17 -encoding UTF-8 -d out $fuentes
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

$classpath = if ($SinDriver) { "out" } else { "out;lib\*" }
$argumentos = @()
if ($Url -ne "") { $argumentos += $Url }

java --enable-native-access=ALL-UNNAMED -cp $classpath co.edu.iudigital.tienda.Main @argumentos
