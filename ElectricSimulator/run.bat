@echo off
REM Compile and run the Electric Charge Simulator
REM Usage: run.bat

set SRC_DIR=src
set OUT_DIR=out

echo === Compilando Simulador de Cargas Electricas ===
if not exist %OUT_DIR% mkdir %OUT_DIR%

REM Collect all .java files
for /r %SRC_DIR% %%f in (*.java) do set SOURCES=!SOURCES! "%%f"

javac -d %OUT_DIR% -sourcepath %SRC_DIR% %SRC_DIR%\simulator\Main.java %SRC_DIR%\simulator\model\*.java %SRC_DIR%\simulator\physics\*.java %SRC_DIR%\simulator\visualization\*.java %SRC_DIR%\simulator\ui\*.java

if %errorlevel% == 0 (
    echo Compilacion exitosa. Iniciando simulador...
    java -cp %OUT_DIR% simulator.Main
) else (
    echo ERROR: La compilacion fallo.
)
pause
