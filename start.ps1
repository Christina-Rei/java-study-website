param(
    [switch]$ConfigureKey,
    [switch]$SmokeTest,
    [ValidateRange(1024,65535)][int]$ApiPort = 8080,
    [ValidateRange(1024,65535)][int]$WebPort = 5173
)
$ErrorActionPreference = 'Stop'
Set-Location -LiteralPath $PSScriptRoot
$homeDir = Join-Path $env:LOCALAPPDATA 'JavaZhixue'
$keyPath = Join-Path $homeDir 'deepseek.dpapi'
$api = "http://127.0.0.1:$ApiPort"
$web = "http://127.0.0.1:$WebPort"
$backend = $frontend = $secret = $null

function Wait-ZhixueReady($process, $url) {
    for ($i=0; $i -lt 90; $i++) {
        if ($process.HasExited) { throw "进程已退出，请检查 MySQL、端口及日志 $homeDir" }
        try {
            $result = Invoke-RestMethod "$url/api/home" -TimeoutSec 3
            if ($result.code -eq 0) { return }
        } catch {}
        Start-Sleep -Milliseconds 800
    }
    throw "等待 $url/api/home 超时。请检查数据库和日志 $homeDir"
}

function Get-FreePort([int]$Start) {
    for ($p = $Start; $p -lt $Start + 100; $p++) {
        $listener = [Net.Sockets.TcpListener]::new([Net.IPAddress]::Loopback, $p)
        try { $listener.Start(); $listener.Stop(); return $p }
        catch { }
    }
    throw "在 $Start 附近找不到空闲端口，请检查端口占用"
}

try {
    New-Item -ItemType Directory -Force -Path $homeDir | Out-Null
    if (!$SmokeTest) {
        if ($ConfigureKey -or (!$env:DEEPSEEK_API_KEY -and !(Test-Path -LiteralPath $keyPath))) {
            $secret = Read-Host '输入新 DeepSeek API Key（隐藏输入，直接回车跳过，原配置不变）' -AsSecureString
            if ($secret.Length) {
                $plain = [System.Net.NetworkCredential]::new('', $secret).Password
                if ($plain -cnotmatch '^sk-[A-Za-z0-9_-]{16,200}$') { throw '密钥格式不正确，未保存。' }
                $plain = $null
                ConvertFrom-SecureString $secret | Set-Content -LiteralPath $keyPath -Encoding ASCII
                Write-Host '已加密保存到当前 Windows 用户目录。重启项目后生效。'
            } else { $secret = $null }
            if ($ConfigureKey) { return }
        } elseif ($env:DEEPSEEK_API_KEY) {
            $secret = ConvertTo-SecureString $env:DEEPSEEK_API_KEY -AsPlainText -Force
        } else {
            $secret = Get-Content -LiteralPath $keyPath -Raw | ForEach-Object {ConvertTo-SecureString $_.Trim()}
        }
    }
    $env:DEEPSEEK_API_KEY = $null
    $ApiPort = Get-FreePort $ApiPort
    $WebPort = Get-FreePort $WebPort
    if ($WebPort -eq $ApiPort) { $WebPort = Get-FreePort ($ApiPort + 1) }
    $api = "http://127.0.0.1:$ApiPort"
    $web = "http://127.0.0.1:$WebPort"
    foreach ($cmd in @('node.exe','npm.cmd','mvn.cmd')) {
        if (!(Get-Command $cmd -ErrorAction SilentlyContinue)) {throw "缺少 $cmd，请安装 JDK 17、Maven 和 Node.js 20 并配置 PATH。"}
    }
    $java = if ($env:JAVA_HOME) {Join-Path $env:JAVA_HOME 'bin\java.exe'} else {(Get-Command java.exe).Source}
    $tempPath = Join-Path $homeDir 'socket'
    if ($tempPath.Length -lt 108) {$tempPath = Join-Path $tempPath ('s' * (109 - $tempPath.Length))}
    New-Item -ItemType Directory -Force -Path $tempPath | Out-Null
    Write-Host '正在构建后端，请确保 MySQL 已启动。默认数据库账号和密码均为 root，可通过 DB_USERNAME 和 DB_PASSWORD 修改。'
    $env:JAVA_TOOL_OPTIONS = "$env:JAVA_TOOL_OPTIONS $([char]34)-Djdk.net.unixdomain.tmpdir=$tempPath$([char]34)"
    & mvn.cmd -q -f backend/pom.xml package -DskipTests
    if ($LASTEXITCODE) {throw '后端构建失败'}
    if ($secret) {
        $env:DEEPSEEK_API_KEY = [System.Net.NetworkCredential]::new('', $secret).Password
        $env:DEEPSEEK_BASE_URL = 'https://api.deepseek.com'
    } else { Write-Host '当前使用站内知识库模式。' }
    $env:KB_IMPORT_ENABLED = 'false'
    if (!$env:JWT_SECRET) {
        $jwtPath = Join-Path $homeDir 'jwt.dpapi'
        if (!(Test-Path -LiteralPath $jwtPath)) {
            $jwt = [Guid]::NewGuid().ToString('N') + [Guid]::NewGuid().ToString('N')
            ConvertTo-SecureString $jwt -AsPlainText -Force | ConvertFrom-SecureString | Set-Content -LiteralPath $jwtPath -Encoding ASCII
        }
        $jwt = ConvertTo-SecureString (Get-Content -LiteralPath $jwtPath -Raw).Trim()
        $env:JWT_SECRET = [System.Net.NetworkCredential]::new('', $jwt).Password
    }
    $backend = Start-Process -FilePath $java -ArgumentList @('-jar','backend/target/java-zhixue-1.0.0.jar','--server.address=127.0.0.1',"--server.port=$ApiPort") -WorkingDirectory $PSScriptRoot -WindowStyle Hidden -PassThru -RedirectStandardOutput "$homeDir\api.log" -RedirectStandardError "$homeDir\api.err"
    foreach ($name in @('DEEPSEEK_API_KEY','DB_PASSWORD','JWT_SECRET','SPRING_DATASOURCE_URL','SPRING_DATASOURCE_PASSWORD','JAVA_TOOL_OPTIONS')) {
        [Environment]::SetEnvironmentVariable($name,$null,'Process')
    }
    $secret = $null
    Write-Host '正在启动前端，首次运行会下载依赖。'
    if (!(Test-Path 'frontend/node_modules/vite/bin/vite.js') -or !(Test-Path 'frontend/node_modules/vue/package.json')) {
        & npm.cmd --prefix frontend install --prefer-offline --no-audit --no-fund
        if ($LASTEXITCODE) {throw '安装前端依赖失败'}
    }
    $env:API_PROXY = $api
    $frontend = Start-Process -FilePath (Get-Command node.exe).Source -ArgumentList @('node_modules/vite/bin/vite.js','--host','127.0.0.1','--port',$WebPort,'--strictPort') -WorkingDirectory (Join-Path $PSScriptRoot 'frontend') -WindowStyle Hidden -PassThru -RedirectStandardOutput "$homeDir\web.log" -RedirectStandardError "$homeDir\web.err"
    Wait-ZhixueReady $backend $api
    Wait-ZhixueReady $frontend $web
    Write-Host "启动成功 $web/  日志目录 $homeDir"
    if (!$SmokeTest) {
        Start-Process "$web/"
        [void](Read-Host '请保持窗口打开。按回车停止前后端')
    }
} catch {
    Write-Host $_.Exception.Message -ForegroundColor Red
    exit 1
} finally {
    foreach ($proc in @($frontend,$backend)) {
        if ($proc -and !$proc.HasExited) {Stop-Process -InputObject $proc -Force -ErrorAction SilentlyContinue}
    }
}
