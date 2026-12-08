# 启动游戏脚本（Windows PowerShell）
# 用法：
#   pwsh -File scripts/run.ps1
#   pwsh -File scripts/run.ps1 -JavaHome "C:\Program Files\Java\jdk-13.0.1"

param(
    [string]$JavaHome = ""
)

$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot

function Resolve-JdkBin {
    param([string]$Hint)
    $candidates = @()
    if ($Hint) { $candidates += $Hint }
    if ($env:JAVA_HOME) { $candidates += $env:JAVA_HOME }
    $onPath = Get-Command javac -ErrorAction SilentlyContinue
    if ($onPath) { $candidates += (Split-Path -Parent $onPath.Source) }
    $candidates += (Get-ChildItem "C:\Program Files\Java" -Directory -ErrorAction SilentlyContinue |
        Sort-Object Name -Descending | ForEach-Object { $_.FullName })

    foreach ($dir in $candidates) {
        $javac = Join-Path $dir "bin\javac.exe"
        if (Test-Path $javac) { return (Join-Path $dir "bin") }
    }
    throw "未找到 JDK。请安装 JDK 11 及以上，或用 -JavaHome 指定 JDK 根目录。"
}

$binDir = Resolve-JdkBin -Hint $JavaHome
$javac = Join-Path $binDir "javac.exe"
$java = Join-Path $binDir "java.exe"

$outDir = Join-Path $root "out"
if (Test-Path $outDir) { Remove-Item $outDir -Recurse -Force }
New-Item -ItemType Directory -Path $outDir | Out-Null

$sources = Get-ChildItem (Join-Path $root "src") -Recurse -Filter *.java | Select-Object -ExpandProperty FullName
& $javac -encoding UTF-8 -d $outDir $sources
if ($LASTEXITCODE -ne 0) { throw "编译失败" }

& $java "-Dfile.encoding=UTF-8" -cp $outDir cn.edu.whut.sept.zuul.Main
