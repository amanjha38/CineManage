$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot
if (-not (Get-Command java -ErrorAction SilentlyContinue) -or -not (Get-Command javac -ErrorAction SilentlyContinue)) {
    throw "Install a Java JDK and ensure java and javac are on your PATH."
}
if (-not (Get-ChildItem "$PSScriptRoot\lib\mysql-connector-j*.jar" -ErrorAction SilentlyContinue)) {
    throw "Copy your MySQL Connector/J JAR into the lib folder first."
}
New-Item -ItemType Directory -Force -Path build | Out-Null
$sources = @(Get-ChildItem "$PSScriptRoot\src\*.java" | ForEach-Object { $_.FullName })
& javac -encoding UTF-8 -cp "lib/*" -d build @sources
if ($LASTEXITCODE -ne 0) { throw "Compilation failed." }
try {
    $env:CINEMANAGE_DB_PASSWORD = [System.Net.NetworkCredential]::new("", (Read-Host "Enter cinemanage_user MySQL password" -AsSecureString)).Password
    & java -cp "build;lib/*" Main
    if ($LASTEXITCODE -ne 0) { throw "CineManage exited with an error." }
}
finally {
    Remove-Item Env:CINEMANAGE_DB_PASSWORD -ErrorAction SilentlyContinue
}
