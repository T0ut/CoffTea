@echo off
setlocal
cd /d "%~dp0"
rem Prefer an installed Eclipse Adoptium 21 JDK over legacy Java 8 in PATH.
set "JAVA_EXE="
for /d %%D in ("%LOCALAPPDATA%\Programs\Eclipse Adoptium\jdk-21*") do if exist "%%~fD\bin\java.exe" set "JAVA_EXE=%%~fD\bin\java.exe"
if not defined JAVA_EXE if defined JAVA_HOME if exist "%JAVA_HOME%\bin\java.exe" set "JAVA_EXE=%JAVA_HOME%\bin\java.exe"
if not defined JAVA_EXE set "JAVA_EXE=java"
"%JAVA_EXE%" -jar CoffTea.jar
if errorlevel 1 pause
