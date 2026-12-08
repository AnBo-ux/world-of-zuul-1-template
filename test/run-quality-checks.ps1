# 使用 JDK 9 或更高版本运行，按 Java 8 API 和语言级别进行检查。
$ErrorActionPreference = 'Stop'
$taskRoot = Split-Path $PSScriptRoot -Parent
Push-Location $taskRoot
try {
    # 每次使用新目录，避免旧文档的权限或占用影响本次检查。
    $taskRun = 'quality-check-' + (Get-Date -Format 'yyyyMMdd-HHmmss') + '-' + [Guid]::NewGuid().ToString('N')
    $taskOutput = Join-Path 'target' $taskRun
    New-Item -ItemType Directory -Force "$taskOutput/classes" | Out-Null
    $taskSources = @(Get-ChildItem src/cn/edu/whut/sept/zuul/*.java | ForEach-Object FullName)
    $taskTests = @(Get-ChildItem test/cn/edu/whut/sept/zuul/*.java | ForEach-Object FullName)
    # 仅关闭新 JDK 对 Java 8 目标级别过旧的工具提示，保留代码检查警告。
    javac --release 8 -encoding UTF-8 -Xlint:all,-options -Werror -d "$taskOutput/classes" $taskSources $taskTests
    if ($LASTEXITCODE -ne 0) { throw 'Compiler quality check failed' }
    # 包括私有成员，检查注释、标签、HTML 和引用，警告同样导致失败。
    javadoc --release 8 -encoding UTF-8 -docencoding UTF-8 -charset UTF-8 -Xdoclint:all -Werror -private -quiet -d "$taskOutput/javadoc" $taskSources
    if ($LASTEXITCODE -ne 0) { throw 'Javadoc quality check failed' }
    Write-Output 'Quality checks passed: compiler lint and Javadoc doclint.'
    Write-Output ("Output directory: " + (Join-Path $taskRoot $taskOutput))
} finally {
    Pop-Location
}
