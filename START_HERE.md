# 🚀 Quick Start - Set JAVA_HOME and Run Backend

## ✅ Your Java Installation Found!

Your Java is located at: **`C:\Program Files\Java\latest\jdk-21`**

## Step 1: Set JAVA_HOME (Choose One Method)

### Method A: User Environment Variable (Permanent - No Admin Needed)

1. Press `Win + X` → **System** → **Advanced system settings**
2. Click **"Environment Variables"**
3. In the **"User variables"** section (top), click **"New"**
4. Variable name: `JAVA_HOME`
5. Variable value: `C:\Program Files\Java\latest\jdk-21`
6. Click **OK**
7. **Close and reopen your PowerShell/terminal**

### Method B: Current Session Only (Temporary)

Open PowerShell in the `backend` folder and run:

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\latest\jdk-21"
```

## Step 2: Verify JAVA_HOME is Set

```powershell
echo $env:JAVA_HOME
```

Should show: `C:\Program Files\Java\latest\jdk-21`

## Step 3: Run the Backend

```powershell
cd backend
mvn spring-boot:run
```

## 🎯 One-Line Solution (Current Session)

If you just want to run it now without permanent setup:

```powershell
cd backend
$env:JAVA_HOME = "C:\Program Files\Java\latest\jdk-21"
mvn spring-boot:run
```

## ⚠️ Important Notes

- **Method A** (User Variable): Set once, works forever (recommended)
- **Method B** (Session Variable): Must set every time you open a new terminal
- After setting JAVA_HOME, **restart your terminal** if using Method A

## 🐛 Troubleshooting

If Maven still can't find Java:
1. Verify: `echo $env:JAVA_HOME`
2. Check Java works: `& "$env:JAVA_HOME\bin\java.exe" -version`
3. Make sure you're in the `backend` folder

