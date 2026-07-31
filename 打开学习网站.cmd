@echo off
chcp 65001 >nul
cd /d "%~dp0"
title 中级经济师学习网站（关闭此窗口即可停止）
start "" powershell -NoProfile -WindowStyle Hidden -Command "Start-Sleep -Seconds 4; Start-Process 'http://localhost:3002'"
echo.
echo   正在打开“稳稳上岸”学习网站……
echo   网站运行期间请保留此窗口；关闭窗口即可停止网站。
echo.
call npm run dev -- --port 3002
