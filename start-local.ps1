# Run in Windows PowerShell after setting DB_USERNAME, DB_PASSWORD and optional DEEPSEEK_API_KEY.
$ErrorActionPreference = 'Stop'
$oldOptions = $env:JAVA_TOOL_OPTIONS
Push-Location -LiteralPath $PSScriptRoot
try {
    $tempPath = Join-Path $PSScriptRoot 'target/local-socket-temp'
    New-Item -ItemType Directory -Force -Path $tempPath | Out-Null
    if ($tempPath.Length -lt 108) {
        $tempPath = Join-Path $tempPath ('s' * (109 - $tempPath.Length))
        New-Item -ItemType Directory -Force -Path $tempPath | Out-Null
    }
    $env:JAVA_TOOL_OPTIONS = "$env:JAVA_TOOL_OPTIONS `"-Djdk.net.unixdomain.tmpdir=$tempPath`""
    $java = if ($env:JAVA_HOME) { Join-Path $env:JAVA_HOME 'bin/java.exe' } else { 'java' }
    mvn.cmd package
    if ($LASTEXITCODE -ne 0) { throw 'Maven package failed' }
    & $java -jar target/java-zhixue-1.0.0.jar
} finally {
    $env:JAVA_TOOL_OPTIONS = $oldOptions
    Pop-Location
}
