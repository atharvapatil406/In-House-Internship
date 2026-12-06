# JDBC Practicals – VS Code Project

## Folder Contents
- `.vscode/settings.json` – Pre-configured so VS Code automatically adds any `.jar` in `lib/` to **Referenced Libraries**.
- `lib/` – Place your `mysql-connector-j-9.x.x.jar` file here.
- `setup_database.sql` – Run this script in MySQL Workbench to create `studentdb`, the `students` table, sample records, and the `getStudent()` stored procedure.
- `JDBCConnection.java` – Basic database connectivity test.
- `InsertStudent.java` – Practical 1: Insert record using `PreparedStatement`.
- `DisplayStudent.java` – Practical 2: Retrieve all records using `Statement` and `ResultSet`.
- `UpdateStudent.java` – Practical 3: Update record using `PreparedStatement`.
- `DeleteStudent.java` – Practical 4: Delete record using `PreparedStatement`.
- `CallableDemo.java` – Practical 5: Execute stored procedure using `CallableStatement`.
- `MetadataDemo.java` – Practical 6: Inspect table columns and data types using `ResultSetMetaData`.

## Quick Setup Steps
1. **Database Setup**: Open `setup_database.sql` in **MySQL Workbench** and execute all statements.
2. **Add JDBC Driver**: Download **MySQL Connector/J** (Platform Independent ZIP), extract `mysql-connector-j-9.x.x.jar`, and copy it into the `lib/` folder.
3. **Update Password**: In each `.java` file, replace `""` with your actual MySQL `` password (tip: in VS Code, press `Ctrl+Shift+H` to Replace in Files across all Java files at once).
4. **Run**: Open any `.java` file in VS Code and click the **Run** button above `main()`.
