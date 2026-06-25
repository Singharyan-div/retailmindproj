# Create output directory for compiled class files
if (-not (Test-Path -Path bin)) {
    New-Item -ItemType Directory -Path bin | Out-Null
}

Write-Host "Compiling RetailMind System..." -ForegroundColor Cyan
# Compile all source files starting from the main App class
javac -d bin -sourcepath src src/com/retailmind/App.java

if ($LASTEXITCODE -eq 0) {
    Write-Host "Compilation successful! Running application..." -ForegroundColor Green
    # Run the application
    java -cp bin com.retailmind.App
} else {
    Write-Host "Compilation failed. Please inspect error logs." -ForegroundColor Red
}
