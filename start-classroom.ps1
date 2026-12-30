param(
    [string]$DbUser = 'root',
    [string]$DbPassword = '123456',
    [switch]$InitDb,
    [switch]$OnlyInit
)

$ErrorActionPreference = 'Stop'
$root = $PSScriptRoot

function Find-Mysql {
    $cmd = Get-Command mysql.exe -ErrorAction SilentlyContinue
    if ($cmd) { return $cmd.Source }
    $searchRoots = @('C:\Program Files\MySQL', 'C:\Program Files (x86)\MySQL', 'D:\MySQL', 'D:\Program Files\MySQL')
    foreach ($dir in $searchRoots) {
        if (Test-Path $dir) {
            $found = Get-ChildItem -Path $dir -Recurse -Filter 'mysql.exe' -ErrorAction SilentlyContinue | Select-Object -First 1
            if ($found) { return $found.FullName }
        }
    }
    return $null
}

if ($InitDb) {
    $sql = Join-Path $root 'database\init.sql'
    if (-not (Test-Path $sql)) {
        Write-Host '[ERROR] database\init.sql not found' -ForegroundColor Red
        exit 1
    }
    $mysql = Find-Mysql
    if (-not $mysql) {
        Write-Host '[ERROR] mysql.exe not found. Import database\init.sql manually with MySQL Workbench.' -ForegroundColor Red
        exit 1
    }
    Write-Host "[INIT] importing database with $mysql" -ForegroundColor Cyan
    $env:MYSQL_PWD = $DbPassword
    cmd /c "`"$mysql`" -u `"$DbUser`" --default-character-set=utf8mb4 < `"$sql`""
    $code = $LASTEXITCODE
    Remove-Item Env:MYSQL_PWD -ErrorAction SilentlyContinue
    if ($code -ne 0) {
        Write-Host '[ERROR] database init failed. Check MySQL account, password and service.' -ForegroundColor Red
        exit 1
    }
    Write-Host '[OK] database initialized.' -ForegroundColor Green
}

if ($OnlyInit) { exit 0 }

$env:DB_USERNAME = $DbUser
$env:DB_PASSWORD = $DbPassword
& (Join-Path $root 'start-dev.ps1')
