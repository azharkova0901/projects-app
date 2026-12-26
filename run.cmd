@echo off
setlocal

rem If a local JDK 21 is installed in the user profile, use it for Maven Wrapper.
if exist "%USERPROFILE%\.jdks\temurin-21.0.13.1+2\bin\java.exe" (
    set "JAVA_HOME=%USERPROFILE%\.jdks\temurin-21.0.13.1+2"
    set "PATH=%JAVA_HOME%\bin;%PATH%"
)

if "%~1"=="" (
    call "%~dp0mvnw.cmd" spring-boot:run
) else (
    call "%~dp0mvnw.cmd" %*
)
endlocal
