param(
    [string]$BaseUrl = 'http://localhost:8080',
    [string]$Username = 'evalbot',
    [string]$Password = '123456',
    [string]$OutDir = (Join-Path $PSScriptRoot 'eval-results')
)

# ============================================================
# 机位规划 Agent 评测脚本
# 用法：powershell -ExecutionPolicy Bypass -File tools\eval-agent.ps1
# 做什么：用 evalbot 账号把 docs\ai-agent-eval.md 里的 20 条固定 query 跑一遍，
#         自动判定「命中」（stops>=1 且每个 spotId 都能在库里查到），
#         结果写到 tools\eval-results\eval-<时间戳>.csv，并打印命中率汇总。
# 注意：每个用户每天 20 次限流，所以必须用专门的 evalbot 账号（没有会自动注册）。
# ============================================================

$ErrorActionPreference = 'Stop'

$queries = @(
    '周六下午在陆家嘴，有2小时，想拍城市夜景，别太难走',
    '外滩夜景',
    '上海拍建筑',
    '武康路街拍，一小时',
    '傍晚外滩拍日落',
    '上海半天轻松拍',
    '杭州西湖日出',
    '周末去西湖，想拍晨雾，两个小时',
    '重庆洪崖洞夜景',
    '重庆晚上拍夜景，别太难走',
    '南京玄武湖风光',
    '南京莫愁湖，想拍日落',
    '周日去玄武湖，带娃轻松一点',
    '雨天室内，想拍建筑',
    '带娃轻松，拍城市夜景',
    '想找个人少好走的地方拍街拍',
    '下午三点想拍建筑，有1小时',
    '早上六点西湖看日出',
    '生日那天想找个地方拍夜景',
    '明天去上海拍风光，日落前一小时'
)

function Post-Json {
    param([string]$Url, $Body, [string]$Token)
    $json = $Body | ConvertTo-Json -Depth 5 -Compress
    $bytes = [System.Text.Encoding]::UTF8.GetBytes($json)
    $headers = @{}
    if ($Token) { $headers['Authorization'] = "Bearer $Token" }
    return Invoke-RestMethod -Method Post -Uri $Url -ContentType 'application/json; charset=utf-8' -Headers $headers -Body $bytes -TimeoutSec 60
}

# ---------- 1) 登录（没有账号就先注册） ----------
$token = $null
try {
    $login = Post-Json "$BaseUrl/api/v1/auth/login" @{ username = $Username; password = $Password } $null
    $token = $login.data.token
} catch {
    try {
        Post-Json "$BaseUrl/api/v1/auth/register" @{ username = $Username; password = $Password; nickname = 'EvalBot' } $null | Out-Null
    } catch {
        # 已存在时注册会失败，直接再登录一次
    }
    $login = Post-Json "$BaseUrl/api/v1/auth/login" @{ username = $Username; password = $Password } $null
    $token = $login.data.token
}
if (-not $token) { throw "登录失败：请确认后端已启动（$BaseUrl）" }
Write-Output ("登录成功：$Username，开始跑 " + $queries.Count + " 条评测 query")
Write-Output ''

# ---------- 2) 逐条调用 + 自动判定 ----------
$rows = @()
$i = 0
foreach ($q in $queries) {
    $i++
    $hit = $false
    $stops = 0
    $fallback = $null
    $costMs = $null
    $spotIds = ''
    $note = ''
    $sw = [System.Diagnostics.Stopwatch]::StartNew()
    try {
        $resp = Post-Json "$BaseUrl/api/v1/agent/plan" @{ query = $q } $token
        $sw.Stop()
        $data = $resp.data
        $costMs = $data.costMs
        $fallback = $data.fallback
        $ids = @($data.stops | ForEach-Object { $_.spotId })
        $stops = $ids.Count
        $spotIds = ($ids -join ';')

        # 事实校验：每个 spotId 都要能通过详情接口查到
        $allOk = $stops -gt 0
        foreach ($id in $ids) {
            if (-not $id) { $allOk = $false; continue }
            try {
                $s = Invoke-RestMethod -Uri "$BaseUrl/api/v1/spots/$id" -TimeoutSec 10
                if ($s.code -ne 0) { $allOk = $false }
            } catch {
                $allOk = $false
            }
        }
        $hit = $allOk
    } catch {
        $sw.Stop()
        $note = $_.Exception.Message
    }

    $rows += [pscustomobject]@{
        序号     = $i
        query    = $q
        命中     = $hit
        stops    = $stops
        fallback = $fallback
        costMs   = $costMs
        墙钟ms   = $sw.ElapsedMilliseconds
        spotIds  = $spotIds
        人工评分 = ''
        备注     = $note
    }
    Write-Output ("[{0,2}/{1}] 命中={2,-5} stops={3} fallback={4,-5} cost={5}ms  {6}" -f $i, $queries.Count, $hit, $stops, $fallback, $costMs, $q)
}

# ---------- 3) 汇总 + 落 CSV ----------
$hitCount = @($rows | Where-Object { $_.命中 }).Count
$validCosts = @($rows | Where-Object { $null -ne $_.costMs } | ForEach-Object { [double]$_.costMs })
$avgCost = if ($validCosts.Count -gt 0) { [math]::Round(($validCosts | Measure-Object -Average).Average, 1) } else { 0 }
$fbCount = @($rows | Where-Object { $_.fallback -eq $true }).Count

New-Item -ItemType Directory -Force -Path $OutDir | Out-Null
$file = Join-Path $OutDir ("eval-" + (Get-Date -Format 'yyyyMMdd-HHmmss') + ".csv")
$rows | Export-Csv -Path $file -NoTypeInformation -Encoding UTF8

Write-Output ''
Write-Output '================ 汇总 ================'
Write-Output ("命中率     : {0}/{1} = {2:P0}" -f $hitCount, $queries.Count, ($hitCount / $queries.Count))
Write-Output ("平均耗时   : {0} ms" -f $avgCost)
Write-Output ("规则模式   : {0} 次（没配 AI_API_KEY 时全是规则模式，属正常）" -f $fbCount)
Write-Output ("结果文件   : {0}" -f $file)
Write-Output '人工评分列留空，打开 CSV 对照 docs\ai-agent-eval.md 的期望结果手动打分(1~5) 即可。'