# Advanced JDBC Concepts – VS Code Project

Complete, runnable implementations of all 6 Advanced JDBC topics ready for VS Code.

## Included Files
- `.vscode/settings.json` – Pre-configured to automatically add `lib/**/*.jar` to **Referenced Libraries**.
- `lib/` – Copy your `mysql-connector-j-*.jar` file into this folder.
- `setup_database.sql` – Creates `products`, `students` (with IDs `101–104`), and `accounts` tables in `studentdb`.
- `DBConnection.java` – Shared database connection (`root` / `NewPass@123`).
- `DataTypesDemo.java` – **Section 1**: `BigDecimal`, `Boolean`, `Date`, `Timestamp`, and `String` mapping.
- `QueryExecutionDemo.java` – **Section 2**: `executeQuery()`, `executeUpdate()`, and generic `execute()`.
- `UpdatableResultSetDemo.java` – **Section 3**: `TYPE_SCROLL_INSENSITIVE` + `CONCUR_UPDATABLE` (`updateRow()`, `insertRow()`, `deleteRow()`).
- `ExceptionAndWarningDemo.java` – **Section 4**: Chained `SQLException` (`getErrorCode()`, `getSQLState()`, `getNextException()`) and `SQLWarning`.
- `TransactionDemo.java` – **Section 5**: Manual transactions (`setAutoCommit(false)`, `commit()`, `rollback()`) and `Savepoint` partial rollbacks.
- `Student.java`, `StudentDAO.java`, `BatchAndDAODemo.java` – **Section 6**: Batch processing (`addBatch()`, `executeBatch()`) and the DAO Design Pattern.

## How to Run
1. Open `setup_database.sql` in **MySQL Workbench** (inside your active connection tab) and execute all statements.
2. Copy your `mysql-connector-j-26.10.0.jar` file into the `lib/` folder.
3. Open any `*Demo.java` file in VS Code and click **Run** above `main()`.
