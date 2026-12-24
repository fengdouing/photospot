# ============================================================
# PhotoSpot 一键启动：MySQL(服务) -> 后端(8080) -> nginx(80)
# 用法：powershell -ExecutionPolicy Bypass -File E:\影点\tools\start-all.ps1
# 说明：AI 模式的 key 走「用户环境变量 AI_API_KEY」，新开的终端会自动继承
# ============================================================
$ErrorActionPreference = 'Continue'

$svc = Get-Service -Name MySQL -ErrorAction SilentlyContinue
if ($svc -and $svc.Status -ne 'Running') { Start-Service MySQL; Write-Output 'MySQL 服务已启动' }
else { Write-Output 'MySQL 已在运行' }
# ---------- 2) 后端 8080 ----------
$up = $false
try { Invoke-RestMethod 'http://127.0.0.1:8080/api/v1/ping' -TimeoutSec 2 | Out-Null; $up = $true } catch {}
if (-not $up) {
    if (Test-Path 'E:\codex\cache\tmp\ai-key.txt') { $env:AI_API_KEY = (Get-Content -Raw 'E:\codex\cache\tmp\ai-key.txt').Trim() }
    if (Test-Path 'E:\codex\cache\tmp\jwt-secret.txt') { $env:JWT_SECRET = (Get-Content -Raw 'E:\codex\cache\tmp\jwt-secret.txt').Trim() }
    Start-Process -FilePath 'E:\Java_study\jdk-21\bin\java.exe' -ArgumentList @('-jar','target\server-0.0.1-SNAPSHOT.jar') -WorkingDirectory 'E:\影点\server' -RedirectStandardOutput 'E:\codex\cache\tmp\backend.out.log' -RedirectStandardError 'E:\codex\cache\tmp\backend.err.log' -WindowStyle Hidden
    for ($i = 0; $i -lt 60; $i++) {
        Start-Sleep -Seconds 1
        try { Invoke-RestMethod 'http://127.0.0.1:8080/api/v1/ping' -TimeoutSec 2 | Out-Null; $up = $true; break } catch {}
    }
}
if ($up) { Write-Output '后端 8080 正常' } else { Write-Output '后端 8080 启动失败，看 E:\codex\cache\tmp\backend.err.log' }

# ---------- 3) nginx 80 ----------
$nginxUp = [bool](Get-NetTCPConnection -LocalPort 80 -State Listen -ErrorAction SilentlyContinue)
if (-not $nginxUp) {
    Start-Process -FilePath 'E:\codex\tools\nginx\nginx.exe' -WorkingDirectory 'E:\codex\tools\nginx' -WindowStyle Hidden
    Start-Sleep -Seconds 2
    $nginxUp = [bool](Get-NetTCPConnection -LocalPort 80 -State Listen -ErrorAction SilentlyContinue)
}
if ($nginxUp) { Write-Output 'nginx 80 正常' } else { Write-Output 'nginx 启动失败' }
Write-Output ''
Write-Output '本机访问：http://localhost/'
Write-Output '公网地址：见 E:\codex\cache\tools\tm80.out.log'
