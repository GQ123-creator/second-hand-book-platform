@echo off
chcp 65001 >nul
echo ========================================
echo 二手商品AI服务启动脚本
echo ========================================
echo.

REM 检查Python是否安装
python --version >nul 2>&1
if errorlevel 1 (
    echo [错误] 未找到Python，请先安装Python 3.8+
    pause
    exit /b 1
)

echo [1/3] 检查Python环境... OK
echo.

REM 检查依赖
echo [2/3] 检查Python依赖...
pip show flask torch torchvision >nul 2>&1
if errorlevel 1 (
    echo [提示] 正在安装依赖...
    pip install -r requirements.txt
) else (
    echo [2/3] 依赖检查... OK
)
echo.

REM 启动服务
echo [3/3] 启动AI服务...
echo.
echo ========================================
echo 服务地址: http://localhost:5000
echo 按 Ctrl+C 停止服务
echo ========================================
echo.

python app.py

pause
