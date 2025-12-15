@echo off
echo 正在启动数据权限控制系统...

REM 设置环境变量
set JAVA_HOME=C:\Program Files\Java\jdk-17
set PATH=%JAVA_HOME%\bin;%PATH%

REM 编译项目
echo 正在编译项目...
call mvn clean compile

REM 启动应用
echo 正在启动应用...
call mvn spring-boot:run

pause