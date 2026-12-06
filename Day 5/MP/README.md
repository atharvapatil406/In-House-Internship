# Student Management System using JDBC

A menu-driven Java console application implementing full CRUD operations and table metadata inspection on MySQL using JDBC (`PreparedStatement`, `ResultSet`, `ResultSetMetaData`, and `try-with-resources`).

## Project Structure
- `.vscode/settings.json` – Automatically adds `lib/**/*.jar` to VS Code **Referenced Libraries**.
- `lib/` – Copy your `mysql-connector-j-*.jar` file here.
- `setup_database.sql` – SQL script to create `studentdb` and the `students` table with sample data.
- `DBConnection.java` – Manages the MySQL database connection (`root` / `NewPass@123`).
- `StudentDAO.java` – Data Access Object handling all `PreparedStatement` queries, dynamic `ResultSet` formatting, and `ResultSetMetaData` inspection.
- `StudentManagementApp.java` – Main class containing the interactive menu and input validation.

## Quick Setup & Run Guide
1. **Run SQL Setup**: Open `setup_database.sql` in **MySQL Workbench** (inside your active connection tab) and execute all statements to recreate the `students` table with the new schema (`id`, `name`, `email`, `age`, `course`, `marks`).
2. **Add JDBC Driver**: Copy your `mysql-connector-j-*.jar` file into the `lib/` folder.
3. **Check Password**: `DBConnection.java` is pre-configured with `USER = "root"` and `PASSWORD = "NewPass@123"`. Edit `DBConnection.java` if your MySQL password is different.
4. **Run Application**: Open `StudentManagementApp.java` in VS Code and click **Run** above `main()`.
