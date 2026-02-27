# PowerShell script to set JAVA_HOME and run Spring Boot application

Write-Host "=== Ocean View Resort - Backend Setup ===" -ForegroundColor Cyan
Write-Host ""

# Try to find Java installation
Write-Host "Searching for Java installation..." -ForegroundColor Yellow

$javaPaths = @(
    "C:\Program Files\Java\jdk-21",
    "C:\Program Files\Java\jdk-21.0.10",
    "C:\Program Files\Java\jdk-17",
    "C:\Program Files\Java\jdk-11",
    "C:\Program Files\Eclipse Adoptium\jdk-21*",
    "C:\Program Files\Eclipse Adoptium\jdk-17*",
    "C:\Program Files\Eclipse Adoptium\jdk-11*"
)

$foundJava = $null

# Check common Java locations
foreach ($path in $javaPaths) {
    $expanded = Resolve-Path $path -ErrorAction SilentlyContinue
    if ($expanded) {
        $javaExe = Join-Path $expanded "bin\java.exe"
        if (Test-Path $javaExe) {
            $foundJava = $expanded
            Write-Host "Found Java at: $foundJava" -ForegroundColor Green
            break
        }
    }
}

# If not found, try to get from java command
if (-not $foundJava) {
    try {
        $javaCmd = Get-Command java -ErrorAction Stop
        $javaDir = Split-Path $javaCmd.Source
        
        # If it's in javapath, try to find actual JDK
        if ($javaDir -like "*javapath*") {
            # Check parent directories
            $parent = Split-Path (Split-Path $javaDir)
            $possiblePaths = @(
                "C:\Program Files\Java\jdk-21",
                "C:\Program Files\Java\jdk-17",
                "C:\Program Files\Java\jdk-11"
            )
            
            foreach ($pp in $possiblePaths) {
                if (Test-Path (Join-Path $pp "bin\java.exe")) {
                    $foundJava = $pp
                    Write-Host "Found Java at: $foundJava" -ForegroundColor Green
                    break
                }
            }
        } else {
            $foundJava = Split-Path $javaDir
            Write-Host "Found Java at: $foundJava" -ForegroundColor Green
        }
    } catch {
        Write-Host "Could not find Java automatically" -ForegroundColor Red
    }
}

# If still not found, prompt user
if (-not $foundJava) {
    Write-Host ""
    Write-Host "Java installation not found automatically." -ForegroundColor Yellow
    Write-Host "Please enter your Java installation path (e.g., C:\Program Files\Java\jdk-21):" -ForegroundColor Yellow
    $foundJava = Read-Host
}

# Verify Java path
if ($foundJava -and (Test-Path (Join-Path $foundJava "bin\java.exe"))) {
    $env:JAVA_HOME = $foundJava
    Write-Host ""
    Write-Host "JAVA_HOME set to: $env:JAVA_HOME" -ForegroundColor Green
    
    # Verify Java version
    Write-Host ""
    Write-Host "Java version:" -ForegroundColor Cyan
    & "$env:JAVA_HOME\bin\java.exe" -version
    
    Write-Host ""
    Write-Host "Starting Spring Boot application..." -ForegroundColor Cyan
    Write-Host ""
    
    # Run Maven
    mvn spring-boot:run
} else {
    Write-Host ""
    Write-Host "ERROR: Invalid Java path or Java not found!" -ForegroundColor Red
    Write-Host "Please ensure Java JDK is installed and set JAVA_HOME manually." -ForegroundColor Yellow
    Write-Host ""
    Write-Host "To set JAVA_HOME manually:" -ForegroundColor Yellow
    Write-Host '  $env:JAVA_HOME = "C:\Program Files\Java\jdk-21"' -ForegroundColor White
    Write-Host "  mvn spring-boot:run" -ForegroundColor White
    exit 1
}

