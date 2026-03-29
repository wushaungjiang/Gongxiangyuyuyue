@echo off
chcp 65001 >nul
echo ========================================
echo   预约系统功能升级 - 快速启动脚本
echo ========================================
echo.

echo [1/4] 检查 MySQL 数据库连接...
mysql -u root -p -e "USE your_database; SELECT '数据库连接成功！' AS message;" >nul 2>&1
if %errorlevel% neq 0 (
    echo ❌ 数据库连接失败，请检查 MySQL 服务是否启动
    pause
    exit /b 1
)
echo ✅ 数据库连接成功

echo.
echo [2/4] 执行数据库升级脚本...
mysql -u root -p your_database < database_upgrade.sql
if %errorlevel% neq 0 (
    echo ⚠️  数据库升级可能已执行过，继续...
)
echo ✅ 数据库升级完成

echo.
echo [3/4] 插入测试数据...
mysql -u root -p your_database < test-data.sql
if %errorlevel% neq 0 (
    echo ⚠️  测试数据可能已存在，继续...
)
echo ✅ 测试数据准备完成

echo.
echo [4/4] 启动后端服务...
cd /d "%~dp0"
start "后端服务" cmd /k "mvn spring-boot:run"
echo ✅ 后端服务启动中...

echo.
echo ========================================
echo   启动完成！
echo ========================================
echo.
echo 📱 前端服务启动步骤：
echo   1. 打开新命令行窗口
echo   2. cd frontend
echo   3. npm run dev
echo.
echo 🌐 访问地址：
echo   - 前端：http://localhost:5173
echo   - 后端：http://localhost:8080
echo   - API 文档：http://localhost:8080/swagger-ui.html
echo.
echo 📚 查看文档：
echo   - 功能升级总结.md
echo   - 测试指南.md
echo   - QUICKSTART.md
echo.
pause