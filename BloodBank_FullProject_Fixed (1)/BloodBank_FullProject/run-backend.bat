@echo off
echo ============================================
echo   Blood Bank Management System - Startup
echo ============================================
echo.
echo Starting Spring Boot backend on port 8070...
echo.
cd backend
call mvn spring-boot:run
pause
