# A-Legado 本地发布打包脚本
# 用法（在工程根目录）：powershell -ExecutionPolicy Bypass -File scripts\build-release.ps1
# 产物：release\ 下的 per-ABI APK、universal APK、SHA256SUMS.txt、mapping\

$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
Set-Location $root

if (-not $env:JAVA_HOME) {
    $candidate = 'C:\Program Files\Eclipse Adoptium\jdk-17.0.21.10002-hotspot'
    if (Test-Path $candidate) { $env:JAVA_HOME = $candidate }
}

$gradle = if (Test-Path "$root\gradlew.bat") { "$root\gradlew.bat" } else { 'gradle' }

Write-Host '[1/4] 编译 Release 变体（per-ABI + universal）...'
& $gradle ':app:assembleAppRelease' --console=plain
if ($LASTEXITCODE -ne 0) { throw '构建失败' }

Write-Host '[2/4] 收集产物...'
$outDir = Join-Path $root 'release'
$apkDir = Join-Path $root 'app\build\outputs\apk\app\release'
$mapFile = Join-Path $root 'app\build\outputs\mapping\appRelease\mapping.txt'

if (Test-Path $outDir) { Remove-Item $outDir -Recurse -Force }
New-Item -ItemType Directory -Path "$outDir\mapping" -Force | Out-Null

Get-ChildItem $apkDir -Filter *.apk | ForEach-Object { Copy-Item $_.FullName $outDir -Force }
if (Test-Path $mapFile) { Copy-Item $mapFile "$outDir\mapping\mapping-appRelease.txt" -Force }
$meta = Join-Path $apkDir 'output-metadata.json'
if (Test-Path $meta) { Copy-Item $meta "$outDir\mapping\output-metadata.json" -Force }

Write-Host '[3/4] 生成 SHA256SUMS.txt...'
$lines = Get-ChildItem $outDir -Filter *.apk | Sort-Object Name | ForEach-Object {
    $hash = (Get-FileHash $_.FullName -Algorithm SHA256).Hash.ToLower()
    "$hash  $($_.Name)"
}
$lines | Set-Content -Path "$outDir\SHA256SUMS.txt" -Encoding utf8NoBOM

Write-Host '[4/4] 完成，产物清单：'
Get-ChildItem $outDir | Select-Object Name, @{n = 'MB'; e = { [math]::Round($_.Length / 1MB, 2) } } | Format-Table -AutoSize
Get-Content "$outDir\SHA256SUMS.txt"
