# 启动校园活动平台（后端 + 前端 + 打开浏览器）
# 用法：在项目根目录执行 powershell -ExecutionPolicy Bypass -File .\start-dev.ps1

$ErrorActionPreference = 'Continue'
$root = $PSScriptRoot
$jar  = Join-Path $root 'backend\target\backend-1.0.0.jar'
$fe   = Join-Path $root 'frontend'

function Test-Port([int]$port) {
    return [bool](netstat -ano | Select-String ":$port.*LISTENING")
}

function Resolve-Java {
    if ($env:JAVA_HOME) {
        $fromHome = Join-Path $env:JAVA_HOME 'bin\java.exe'
        if (Test-Path $fromHome) { return $fromHome }
    }
    $command = Get-Command java.exe -ErrorAction SilentlyContinue
    if ($command) { return $command.Source }
    return $null
}

function Resolve-Npm {
    $command = Get-Command npm.cmd -ErrorAction SilentlyContinue
    if ($command) { return $command.Source }
    $command = Get-Command npm -ErrorAction SilentlyContinue
    if ($command) { return $command.Source }
    return $null
}

Write-Host '=== 校园活动平台启动 ===' -ForegroundColor Cyan

# 后端
if (Test-Port 8080) {
    Write-Host '[跳过] 后端已在 8080 运行' -ForegroundColor Yellow
} else {
    if (-not (Test-Path $jar)) {
        Write-Host '[错误] 找不到后端 jar，请先执行：' -ForegroundColor Red
        Write-Host "  cd `"$root`"; .\mvnw.cmd package -DskipTests"
        exit 1
    }
    $java = Resolve-Java
    if (-not $java) {
        Write-Host '[错误] 找不到 Java。请安装 JDK 21，或设置 JAVA_HOME 后重试。' -ForegroundColor Red
        exit 1
    }
    Write-Host '[启动] 后端...' -ForegroundColor Green
    Start-Process -FilePath $java -ArgumentList '-jar', $jar `
        -WindowStyle Hidden `
        -RedirectStandardOutput (Join-Path $root 'backend\target\app.log') `
        -RedirectStandardError  (Join-Path $root 'backend\target\app-err.log')
    for ($i = 0; $i -lt 30; $i++) {
        Start-Sleep -Seconds 2
        if (Test-Port 8080) { break }
    }
}

# 前端
if (Test-Port 5173) {
    Write-Host '[跳过] 前端已在 5173 运行' -ForegroundColor Yellow
} else {
    $npm = Resolve-Npm
    if (-not $npm) {
        Write-Host '[错误] 找不到 npm。请安装 Node.js 并确保 npm 在 PATH 中。' -ForegroundColor Red
        exit 1
    }
    if (-not (Test-Path (Join-Path $fe 'node_modules'))) {
        Write-Host '[提示] 未找到 frontend\node_modules，将无法启动前端。请先在 frontend 目录执行 npm install。' -ForegroundColor Yellow
    }
    Write-Host '[启动] 前端...' -ForegroundColor Green
    Start-Process -FilePath $npm -ArgumentList 'run', 'dev' `
        -WorkingDirectory $fe -WindowStyle Hidden `
        -RedirectStandardOutput (Join-Path $fe 'vite.log') `
        -RedirectStandardError  (Join-Path $fe 'vite-err.log')
    for ($i = 0; $i -lt 40; $i++) {
        Start-Sleep -Seconds 2
        if (Test-Port 5173) { break }
    }
}

Write-Host ''
if ((Test-Port 8080) -and (Test-Port 5173)) {
    Write-Host '就绪：http://localhost:5173' -ForegroundColor Green
    Write-Host '测试账号：tom / 123456'
    $lanIps = Get-NetIPAddress -AddressFamily IPv4 -ErrorAction SilentlyContinue |
        Where-Object {
            $_.IPAddress -notlike '127.*' -and
            $_.IPAddress -notlike '169.254.*' -and
            $_.InterfaceAlias -notmatch 'vEthernet|Loopback|Virtual|VMware|VirtualBox'
        } |
        Select-Object -ExpandProperty IPAddress -Unique
    if ($lanIps) {
        Write-Host ''
        Write-Host '局域网访问（笔记本和教室电脑连同一个 WiFi 或手机热点）：' -ForegroundColor Cyan
        foreach ($ip in $lanIps) { Write-Host "  http://$ip`:5173" }
        Write-Host '打不开时请允许 Windows 防火墙放行 Node，或改用手机热点。' -ForegroundColor Yellow
    }
    Start-Process 'http://localhost:5173'
} else {
    Write-Host '启动失败，请检查：' -ForegroundColor Red
    Write-Host '  后端日志 backend\target\app-err.log'
    Write-Host '  前端日志 frontend\vite-err.log'
}

Write-Host ''
Write-Host '按任意键关闭窗口（服务会继续在后台运行）'
$null = $Host.UI.RawUI.ReadKey('NoEcho,IncludeKeyDown')
