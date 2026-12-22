@echo off
REM Copia la app a XAMPP e importa la base de datos (Apache y MySQL deben estar encendidos).
REM Si XAMPP no esta en C:\xampp, cambia la ruta de abajo.
set XAMPP=C:\xampp
xcopy /E /I /Y "%~dp0vetcan" "%XAMPP%\htdocs\vetcan"
"%XAMPP%\mysql\bin\mysql.exe" -u root --default-character-set=utf8mb4 < "%~dp0vetcan.sql"
echo.
echo Listo. Abre http://localhost/vetcan/login.php
pause
