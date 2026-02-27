# Simple script to set JAVA_HOME for current session
# Run this in PowerShell: .\set-java-home.ps1

Write-Host "=== Setting JAVA_HOME ===" -ForegroundColor Cyan
Write-Host ""

# Try to auto-detect Java
$javaPaths = @(
    "C:\Program Files\Java\jdk-21",
    "C:\Program Files\Java\jdk-21.0.10",
    "C:\Program Files\Java\jdk-17",
    "C:\Program Files\Java\jdk-11",
    "C:\Program Files\Eclipse Adoptium\jdk-21.0.10-hotspot",
    "C:\Program Files\Eclipse Adoptium\jdk-17.0.10-hotspot"
)

$foundJava = $null

foreach ($path in $javaPaths) {
    if (Test-Path "$path\bin\java.exe") {
        $foundJava = $path
        break
    }
}

if ($foundJava) {
    $env:JAVA_HOME = $foundJava
    Write-Host "JAVA_HOME set to: $env:JAVA_HOME" -ForegroundColor Green
    Write-Host ""
    Write-Host "Java version:" -ForegroundColor Cyan
    & "$env:JAVA_HOME\bin\java.exe" -version
    Write-Host ""
    Write-Host "JAVA_HOME is now set for this PowerShell session." -ForegroundColor Green
    Write-Host "You can now run: mvn spring-boot:run" -ForegroundColor Yellow
} else {
    Write-Host "Java not found automatically." -ForegroundColor Yellow
    Write-Host ""
    Write-Host "Please set JAVA_HOME manually:" -ForegroundColor Yellow
    Write-Host '  $env:JAVA_HOME = "C:\Program Files\Java\jdk-21"' -ForegroundColor White
    Write-Host ""
    Write-Host "To find your Java installation, run:" -ForegroundColor Yellow
    Write-Host '  Get-ChildItem "C:\Program Files\Java" -ErrorAction SilentlyContinue' -ForegroundColor White
}

