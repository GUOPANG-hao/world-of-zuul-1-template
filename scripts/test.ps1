# 本地构建与测试脚本（Windows PowerShell）
# 用法：
#   pwsh -File scripts/test.ps1
#   pwsh -File scripts/test.ps1 -JavaHome "C:\Program Files\Java\jdk-13.0.1"
# 说明：首次运行会把 JUnit 控制台启动器下载到 .cache 目录（该目录已被 .gitignore 忽略）。

param(
    [string]$JavaHome = "",
    [string]$JUnitVersion = "1.10.2"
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
Write-Host "使用 JDK: $binDir"

$cacheDir = Join-Path $root ".cache"
$outDir = Join-Path $root "out"
$junitJar = Join-Path $cacheDir "junit-platform-console-standalone-$JUnitVersion.jar"

if (-not (Test-Path $junitJar)) {
    New-Item -ItemType Directory -Force -Path $cacheDir | Out-Null
    $url = "https://repo1.maven.org/maven2/org/junit/platform/junit-platform-console-standalone/$JUnitVersion/junit-platform-console-standalone-$JUnitVersion.jar"
    Write-Host "下载 JUnit: $url"
    $ProgressPreference = "SilentlyContinue"
    Invoke-WebRequest -Uri $url -OutFile $junitJar -TimeoutSec 120
}

if (Test-Path $outDir) { Remove-Item $outDir -Recurse -Force }
New-Item -ItemType Directory -Path $outDir | Out-Null

$sources = @()
$sources += Get-ChildItem (Join-Path $root "src") -Recurse -Filter *.java | Select-Object -ExpandProperty FullName
$sources += Get-ChildItem (Join-Path $root "test") -Recurse -Filter *.java | Select-Object -ExpandProperty FullName

Write-Host "编译 $($sources.Count) 个源文件..."
& $javac -encoding UTF-8 -Xlint:all -cp $junitJar -d $outDir $sources
if ($LASTEXITCODE -ne 0) { throw "编译失败" }

Write-Host "运行单元测试..."
& $java -jar $junitJar execute -cp $outDir --scan-classpath=$outDir --details=summary --disable-ansi-colors
if ($LASTEXITCODE -ne 0) { throw "存在失败的测试用例" }
