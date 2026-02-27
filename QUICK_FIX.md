# Quick Fix: Set JAVA_HOME Without Admin Rights

Since you can't modify System Variables, here are **3 easy solutions**:

## ✅ Solution 1: Set as User Variable (Recommended)

1. Open Environment Variables (Win + X → System → Advanced → Environment Variables)
2. In the **"User variables"** section (top section), click **"New"**
3. Variable name: `JAVA_HOME`
4. Variable value: Your Java path (e.g., `C:\Program Files\Java\jdk-21`)
5. Click OK
6. **Restart your terminal/PowerShell**
7. Verify: `echo $env:JAVA_HOME`

## ✅ Solution 2: Set for Current Session (Temporary)

Open PowerShell in the `backend` folder and run:

```powershell
# Option A: Use the script
.\set-java-home.ps1

# Option B: Set manually (replace with your actual Java path)
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"

# Verify
echo $env:JAVA_HOME
java -version

# Now run Maven
mvn spring-boot:run
```

**Note:** This only works for the current PowerShell window. You'll need to set it again each time you open a new terminal.

## ✅ Solution 3: Find Your Java Path First

If you're not sure where Java is installed:

```powershell
# Check common locations
Get-ChildItem "C:\Program Files\Java" -ErrorAction SilentlyContinue
Get-ChildItem "C:\Program Files\Eclipse Adoptium" -ErrorAction SilentlyContinue

# Or check where java.exe is
(Get-Command java).Source
```

Then use that path in Solution 1 or 2.

## 🚀 Quick Start Commands

After setting JAVA_HOME (using any method above):

```powershell
cd backend
mvn spring-boot:run
```

## 💡 Why User Variables Work

User variables don't require admin rights and work just as well for development. They're specific to your user account, which is perfect for this project.

