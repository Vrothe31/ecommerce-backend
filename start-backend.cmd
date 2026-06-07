@echo off
title ShopZone Backend
if "%JAVA_HOME%"=="" set "JAVA_HOME=C:\Program Files\Java\jdk-21"
cd /d "%~dp0"
echo Starting Spring Boot on http://localhost:8080 ...
echo Make sure MySQL password in application.properties is correct!
call mvnw.cmd spring-boot:run
