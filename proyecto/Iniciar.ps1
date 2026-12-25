$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
function Comprobar-Resultado {
    if ($LASTEXITCODE -ne 0) { throw "Error de ejecución ($LASTEXITCODE). Revise el mensaje anterior." }
}
if (-not (Test-Path .clave-local)) {
    $bytes = New-Object byte[] 24
    $rng = [Security.Cryptography.RandomNumberGenerator]::Create()
    $rng.GetBytes($bytes)
    $rng.Dispose()
    [Convert]::ToBase64String($bytes) | Set-Content .clave-local -Encoding Ascii
}
$env:DB_PASSWORD = (Get-Content .clave-local -Raw).Trim()
docker compose up -d --wait
Comprobar-Resultado
.\mvnw.cmd clean verify
Comprobar-Resultado
java -jar target/colecciones-0.0.1-SNAPSHOT.jar
Comprobar-Resultado
