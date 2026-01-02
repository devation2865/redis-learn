Write-Host "正在运行 Redis 连接测试..." -ForegroundColor Green

# 设置此项目使用 Java 17（仅在此脚本运行时生效）
$env:JAVA_HOME = "D:\Program Files\AdoptOpen\jdk-17.0.17+10"
Write-Host "使用 Java 版本: $env:JAVA_HOME" -ForegroundColor Yellow
& "$env:JAVA_HOME\bin\java.exe" -version

# 运行测试
Write-Host "`n开始运行测试..." -ForegroundColor Green
mvn test -Dtest=TicketApplicationTests#testRedisConnection

