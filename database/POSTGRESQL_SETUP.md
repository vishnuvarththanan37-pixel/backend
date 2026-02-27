# PostgreSQL Setup Guide

## Prerequisites
- PostgreSQL installed and running
- pgAdmin or psql command line tool

## Step 1: Create Database

### Using pgAdmin:
1. Open pgAdmin
2. Connect to your PostgreSQL server
3. Right-click on "Databases" → **Create** → **Database**
4. Database name: `ocean_view_resort`
5. Owner: `postgres`
6. Click **Save**

### Using psql Command Line:
```sql
psql -U postgres
CREATE DATABASE ocean_view_resort;
\c ocean_view_resort
```

## Step 2: Run Schema Script

### Using pgAdmin:
1. Right-click on `ocean_view_resort` database
2. Click **Query Tool**
3. Go to **File** → **Open File**
4. Navigate to: `D:\Ocean View Resort Reservation System\database\schema_postgresql.sql`
5. Click **Execute** (⚡ icon) or press `F5`

### Using psql Command Line:
```bash
psql -U postgres -d ocean_view_resort -f "D:\Ocean View Resort Reservation System\database\schema_postgresql.sql"
```

## Step 3: Verify Setup

Run this query to verify:

```sql
-- Check tables
SELECT table_name FROM information_schema.tables 
WHERE table_schema = 'public' 
AND table_name IN ('users', 'reservations', 'rooms');

-- Check admin user
SELECT name, email, role FROM users WHERE role = 'admin';

-- Check rooms
SELECT room_type, rate_per_night, is_available FROM rooms;
```

## Step 4: Configuration Already Updated

The following files have been updated:
- ✅ `backend/pom.xml` - PostgreSQL driver added
- ✅ `backend/src/main/resources/application.properties` - PostgreSQL connection configured

Connection details:
- **URL**: `jdbc:postgresql://localhost:5432/ocean_view_resort`
- **Username**: `postgres`
- **Password**: `12345678`

## Step 5: Run the Application

```powershell
cd "D:\Ocean View Resort Reservation System\backend"
$env:JAVA_HOME = "C:\Program Files\Java\latest\jdk-21"
mvn clean install
mvn spring-boot:run
```

## Troubleshooting

### "database does not exist"
- Make sure you created the database first (Step 1)
- Verify database name is exactly: `ocean_view_resort`

### "password authentication failed"
- Check password in `application.properties` matches your PostgreSQL password
- Default password set: `12345678`

### "connection refused"
- Make sure PostgreSQL service is running
- Check PostgreSQL is listening on port 5432
- Verify connection in pgAdmin first

### "relation does not exist"
- Make sure you ran the `schema_postgresql.sql` script
- Check you're connected to the correct database

## Default Admin Login

After setup, you can login with:
- **Email**: `admin@oceanview.com`
- **Password**: `admin123`

