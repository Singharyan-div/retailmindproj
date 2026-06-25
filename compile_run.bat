@echo off
echo Compiling RetailMind System...

REM Create bin directory if it doesn't exist
if not exist bin (
    mkdir bin
)

REM Compile Java source files
javac -d bin -sourcepath src src/com/retailmind/App.java

if %ERRORLEVEL% equ 0 (
    echo Compilation successful! Running application...
    echo.
    java -cp bin com.retailmind.App
) else (
    echo Compilation failed. Please inspect errors above.
    pause
)
