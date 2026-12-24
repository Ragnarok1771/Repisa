@echo off
rem Doble clic (o arrastra un APK encima). Abre firmar-repisa.ps1 sin cambiar nada de Windows.
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0firmar-repisa.ps1" -Accion firmar -Apk "%~1"
