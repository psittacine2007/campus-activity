# 启动校园活动平台（后端 + 前端 + 打开浏览器）
# 用法：右键 → 使用 PowerShell 运行

$ErrorActionPreference = 'Continue'
$root = 'D:\Code\campus-activity'
$jar  = Join-Path $root 'backend\target\backend-1.0.0.jar'
$fe   = Join-Path $root 'frontend'

function Test-Port([int]$port) {
    return [bool](netstat -ano | Select-String ":$port.*LISTENING")
}

Write-Host '=== 校园活动平台启动 ===' -ForegroundColor Cyan

# 后端
if (Test-Port 8080) {
    Write-Host '[跳过] 后端已在 8080 运行' -ForegroundColor Yellow
} else {
    if (-not (Test-Path $jar)) {
        Write-Host '[错误] 找不到后端 jar，请先执行：' -ForegroundColor Red
        Write-Host '  cd D:\Code\campus-activity; .\mvnw.cmd package -DskipTests'
        exit 1
    }
    Write-Host '[启动] 后端...' -ForegroundColor Green
    Start-Process -FilePath 'D:\java\bin\java.exe' -ArgumentList '-jar', $jar `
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
    Write-Host '[启动] 前端...' -ForegroundColor Green
    Start-Process -FilePath 'C:\Program Files\nodejs\npm.cmd' -ArgumentList 'run', 'dev' `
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
    Start-Process 'http://localhost:5173'
} else {
    Write-Host '启动失败，请检查：' -ForegroundColor Red
    Write-Host '  后端日志 backend\target\app-err.log'
    Write-Host '  前端日志 frontend\vite-err.log'
}

Write-Host ''
Write-Host '按任意键关闭窗口（服务会继续在后台运行）'
$null = $Host.UI.RawUI.ReadKey('NoEcho,IncludeKeyDown')
