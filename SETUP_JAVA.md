# Fixing Java Path Issue for Maven

## Problem
Maven cannot find Java: `Could not exec java: Unable to find java in D:`

## Quick Solution (Easiest)

**Use the provided script:**
```powershell
cd backend
.\run-backend.ps1
```

Or on Windows Command Prompt:
```cmd
cd backend
run-backend.bat
```

## Manual Solutions

### Option 1: Set JAVA_HOME Environment Variable (Recommended)

1. **Find your Java installation path:**
   - Open Command Prompt or PowerShell
   - Run: `where java`
   - Note the path (usually something like `C:\Program Files\Java\jdk-21`)

2. **Set JAVA_HOME temporarily (for current session):**
   ```powershell
   $env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
   ```

3. **Or set JAVA_HOME permanently:**
   - Press `Win + X` and select "System"
   - Click "Advanced system settings"
   - Click "Environment Variables"
   - Under "System variables", click "New"
   - Variable name: `JAVA_HOME`
   - Variable value: Your Java installation path (e.g., `C:\Program Files\Java\jdk-21`)
   - Click OK
   - Also add `%JAVA_HOME%\bin` to your PATH variable if not already there

4. **Restart your terminal/PowerShell** after setting environment variables

### Option 2: Use Maven Wrapper with Java Path

If you can't set JAVA_HOME, you can specify Java path directly in Maven:

```powershell
# Find your Java path first
where java

# Then run Maven with explicit Java path
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
mvn spring-boot:run
```

### Option 3: Check Java Installation

Verify Java is properly installed:
```powershell
java -version
javac -version
```

If `javac` doesn't work, you might only have JRE installed, not JDK. You need JDK for development.

### Quick Fix for Current Session

Run these commands in PowerShell (replace path with your actual Java installation):

```powershell
# Set JAVA_HOME for current session
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"

# Verify it's set
echo $env:JAVA_HOME

# Now try running Maven again
cd backend
mvn spring-boot:run
```

### Finding Your Java Installation

If you're not sure where Java is installed, try:

```powershell
# Method 1: Check common locations
Get-ChildItem "C:\Program Files\Java" -ErrorAction SilentlyContinue
Get-ChildItem "C:\Program Files (x86)\Java" -ErrorAction SilentlyContinue

# Method 2: Check registry
Get-ItemProperty "HKLM:\SOFTWARE\JavaSoft\Java Development Kit\*" | Select-Object PSChildName, JavaHome

# Method 3: Check where java.exe points to
(Get-Command java).Source
```

### After Setting JAVA_HOME

1. Close and reopen your terminal/PowerShell
2. Verify: `echo $env:JAVA_HOME`
3. Try Maven again: `mvn spring-boot:run`

