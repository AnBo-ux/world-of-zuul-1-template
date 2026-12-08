# 在项目根目录执行：powershell -ExecutionPolicy Bypass -File test/run-tests.ps1
$ErrorActionPreference = 'Stop'
$taskRoot = Split-Path $PSScriptRoot -Parent
Push-Location $taskRoot
try {
    $taskOutput = Join-Path $taskRoot 'target/dispatch-check'
    New-Item -ItemType Directory -Force $taskOutput | Out-Null
    $taskSources = @(Get-ChildItem src/cn/edu/whut/sept/zuul/*.java | ForEach-Object FullName) + @(Get-ChildItem test/cn/edu/whut/sept/zuul/*.java | ForEach-Object FullName)
    javac -source 8 -target 8 -encoding UTF-8 -d $taskOutput $taskSources
    if ($LASTEXITCODE -ne 0) { throw 'Compilation failed' }
    java -cp $taskOutput cn.edu.whut.sept.zuul.CommandDispatchTest
    if ($LASTEXITCODE -ne 0) { throw 'Command dispatch tests failed' }
    java -cp $taskOutput cn.edu.whut.sept.zuul.ParserInputTest
    if ($LASTEXITCODE -ne 0) { throw 'Parser input tests failed' }
    java -cp $taskOutput cn.edu.whut.sept.zuul.LookItemsTest
    if ($LASTEXITCODE -ne 0) { throw 'Look and items tests failed' }
    java -cp $taskOutput cn.edu.whut.sept.zuul.BackHistoryTest
    if ($LASTEXITCODE -ne 0) { throw 'Back history tests failed' }
    java -cp $taskOutput cn.edu.whut.sept.zuul.PlayerInventoryTest
    if ($LASTEXITCODE -ne 0) { throw 'Player inventory tests failed' }
    java -cp $taskOutput cn.edu.whut.sept.zuul.MagicCookieTest
    if ($LASTEXITCODE -ne 0) { throw 'Magic cookie tests failed' }
    java -cp $taskOutput cn.edu.whut.sept.zuul.TransportRoomTest
    if ($LASTEXITCODE -ne 0) { throw 'Transport room tests failed' }
    $taskInput = @('help', 'go', 'go south', 'go east', 'go north', 'go west', 'go north', 'unknown', '', 'quit extra', 'quit')
    $taskResult = ($taskInput | java -cp $taskOutput cn.edu.whut.sept.zuul.Main) -join "
"
    if ($LASTEXITCODE -ne 0) { throw 'Game failed' }
    foreach ($taskExpected in @('go  quit  look  back  take  drop  items  eat  help', 'Go where?', 'You are in a computing lab.', 'You are in the computing admin office.', 'There is no door!', "I don't know what you mean...", 'Quit what?', 'Thank you for playing.  Good bye.')) {
        if (-not $taskResult.Contains($taskExpected)) { throw "Missing expected output: $taskExpected" }
    }
    Write-Output 'Game regression: all checks passed.'
} finally {
    Pop-Location
}
