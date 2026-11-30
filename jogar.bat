@echo off
cd /d "%~dp0"
java Jogo.java
if errorlevel 1 pause
