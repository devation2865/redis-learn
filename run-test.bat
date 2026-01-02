@echo off
echo 正在运行 Redis 连接测试...

REM 设置此项目使用 Java 17（仅在此脚本运行时生效）
set JAVA_HOME=D:\Program Files\AdoptOpen\jdk-17.0.17+10
echo 使用 Java 版本: %JAVA_HOME%
"%JAVA_HOME%\bin\java.exe" -version

REM 运行测试
echo.
echo 开始运行测试...
mvn test -Dtest=TicketApplicationTests#testRedisConnection
pause

