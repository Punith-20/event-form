# PowerShell Script to setup, compile, and run the Event Registration System

$ErrorActionPreference = "Stop"

# 1. Create bin folder if not exists
if (!(Test-Path bin)) {
    New-Item -ItemType Directory -Path bin | Out-Null
    Write-Host "Created bin/ directory." -ForegroundColor Green
}

# 2. Check for SQLite JDBC driver
$jarPath = "lib/sqlite-jdbc-3.42.0.0.jar"
if (!(Test-Path $jarPath)) {
    Write-Host "Downloading SQLite JDBC driver..." -ForegroundColor Yellow
    if (!(Test-Path lib)) {
        New-Item -ItemType Directory -Path lib | Out-Null
    }
    Invoke-WebRequest -Uri "https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.42.0.0/sqlite-jdbc-3.42.0.0.jar" -OutFile $jarPath
    Write-Host "Driver downloaded successfully." -ForegroundColor Green
} else {
    Write-Host "SQLite JDBC driver found." -ForegroundColor Green
}

# 3. Find and compile all Java source files
Write-Host "Compiling Java source files..." -ForegroundColor Yellow
$javaFiles = Get-ChildItem -Path src -Filter *.java -Recurse | ForEach-Object { $_.FullName }

if ($javaFiles.Count -eq 0) {
    Write-Error "No Java source files found under 'src/' directory."
}

# Compile command
javac -cp "lib/sqlite-jdbc-3.42.0.0.jar" -d bin $javaFiles
Write-Host "Compilation complete." -ForegroundColor Green

# 4. Launch the application
Write-Host "Running Event Registration System..." -ForegroundColor Green
java -cp "bin;lib/sqlite-jdbc-3.42.0.0.jar" com.eventreg.Main
