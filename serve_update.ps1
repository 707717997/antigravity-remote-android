param(
    [int]$Port = 8765,
    [int]$VersionCode = 3,
    [string]$VersionName = "1.2.0",
    [string]$Changelog = "1. 新增应用内自动检查更新与一键下载安装`n2. 浅色皮肤与实时中文菜单汉化"
)

$dir = Split-Path -Parent $MyInvocation.MyCommand.Path
$apkName = "latest.apk"
$srcApk = Get-ChildItem "$dir\AntigravityRemote-v*.apk" | Sort-Object LastWriteTime -Descending | Select-Object -First 1
if (-not $srcApk) {
    Write-Error "未找到已编译的 APK 文件。"
    exit 1
}
Copy-Item $srcApk.FullName "$dir\$apkName" -Force

$ip = (Get-NetIPAddress -AddressFamily IPv4 | Where-Object {
    $_.IPAddress -notlike "127.*" -and $_.IPAddress -notlike "169.254.*" -and $_.IPAddress -notlike "198.18.*" -and $_.InterfaceAlias -notlike "*Loopback*" -and $_.InterfaceAlias -notlike "*Mihomo*"
} | Select-Object -First 1).IPAddress
if (-not $ip) { $ip = "127.0.0.1" }

$meta = @{
    versionCode = $VersionCode
    versionName = $VersionName
    apkUrl      = "http://${ip}:${Port}/${apkName}"
    changelog   = $Changelog
} | ConvertTo-Json -Depth 3

Set-Content -Path "$dir\update.json" -Value $meta -Encoding UTF8

Write-Output "=========================================="
Write-Output "本地更新服务已启动！"
Write-Output "手机 App 设置 -> 更新源地址 填写："
Write-Output "  http://${ip}:${Port}/update.json"
Write-Output "当前发布 APK: $($srcApk.Name) -> $apkName"
Write-Output "按 Ctrl+C 停止服务"
Write-Output "=========================================="

Set-Location $dir
python -m http.server $Port --bind 0.0.0.0
