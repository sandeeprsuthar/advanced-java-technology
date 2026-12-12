# JDBC Practicals: Basic to Advanced

**Author:** sandeeprsuthar

26 Java programs that cover JDBC step by step, using **MySQL** and a sample `student` table.

## Important notes

- **Run `setup.sql` again.** It now also creates the `users` and `product` tables. Running it again won't delete your existing data.
- **Set your MySQL password** in `db.properties`, as well as in `DBUtil.java` and `P01_TestConnection.java`.
- **Logins for P19:** `admin` / `admin123` and `sandeep` / `java@123`.

## Programs

| # | Program | Topic | Level |
|---|---|---|---|
| 01 | `P01_TestConnection` | The 5 steps of JDBC, loading the driver, `DriverManager` | Basic |
| 02 | `P02_CreateTable` | `Statement`, DDL with `executeUpdate()`, try-with-resources | Basic |
| 03 | `P03_InsertRecords` | `INSERT` with `Statement` | Basic |
| 04 | `P04_SelectRecords` | `executeQuery()`, reading a `ResultSet` | Basic |
| 05 | `P05_UpdateDelete` | `UPDATE` and `DELETE` | Basic |
| 06 | `P06_PreparedInsert` | `PreparedStatement` with keyboard input | Intermediate |
| 07 | `P07_PreparedSearch` | Parameterised search, preventing SQL injection | Intermediate |
| 08 | `P08_CallableProcedure` | `CallableStatement`, IN/OUT parameters, stored procedures | Intermediate |
| 09 | `P09_Transaction` | `setAutoCommit(false)`, `commit()`, `rollback()` | Advanced |
| 10 | `P10_BatchInsert` | `addBatch()` / `executeBatch()` | Advanced |
| 11 | `P11_ScrollableResultSet` | `first()`, `last()`, `absolute()`, `relative()`, `previous()` | Advanced |
| 12 | `P12_UpdatableResultSet` | `updateRow()`, `insertRow()`, `deleteRow()` | Advanced |
| 13 | `P13_MetaData` | `DatabaseMetaData`, `ResultSetMetaData` | Advanced |
| 14 | `P14_ImageBlob` | Storing and retrieving an image as a BLOB | Advanced |
| 15 | `P15_RowSetDemo` | `JdbcRowSet` (connected) and `CachedRowSet` (disconnected) | Advanced |
| 16 | `P16_StudentDAO` | DAO design pattern with full CRUD | Advanced |

### More variations

| # | Program | Topic |
|---|---|---|
| 17 | `P17_MenuDrivenCRUD` | Menu-driven insert / view / search / update / delete with `switch` |
| 18 | `P18_PropertiesConfig` | Reading connection details from `db.properties` |
| 19 | `P19_LoginValidation` | Login check against a `users` table, 3 attempts |
| 20 | `P20_GeneratedKeys` | `RETURN_GENERATED_KEYS` and `AUTO_INCREMENT` ids |
| 21 | `P21_Savepoint` | `setSavepoint()` and partial rollback |
| 22 | `P22_ReportQueries` | `COUNT`, `AVG`, `MAX`, `MIN`, `GROUP BY`, `LIKE` |
| 23 | `P23_Pagination` | Page-by-page results with `LIMIT` and `OFFSET` |
| 24 | `P24_CsvExportImport` | Exporting a table to CSV and importing it back with a batch |
| 25 | `P25_StatementVsPrepared` | Speed of `Statement` vs `PreparedStatement` vs batch |
| 26 | `P26_SwingStudentForm` | Swing GUI form with a `JTable`: add, update, delete |

`DBUtil.java` holds the connection details in one place, and most programs use it.
`P18` reads them from `db.properties` instead.

## Setup

1. **Install MySQL** (8.x recommended) and remember your root password.
2. **Create the database**, tables and stored procedures:
   ```
   mysql -u root -p < setup.sql
   ```
3. **Download the MySQL driver**: get `mysql-connector-j-<version>.jar` from
   https://dev.mysql.com/downloads/connector/j/ (choose "Platform Independent").
   Copy the jar into this folder. The repository's `.gitignore` keeps it out of Git.
4. **Set your password**: edit `USER` and `PASSWORD` in `DBUtil.java` and in `P01_TestConnection.java`,
   and `db.user` / `db.password` in `db.properties`.

Sample logins for P19 (created by `setup.sql`): `admin` / `admin123` and `sandeep` / `java@123`.

## Compile and run

**Windows**
```
javac *.java
java -cp ".;mysql-connector-j-9.1.0.jar" P01_TestConnection
```

**Linux / macOS**
```
javac *.java
java -cp ".:mysql-connector-j-9.1.0.jar" P01_TestConnection
```

Replace the jar name with the version you downloaded. Run the programs in order the first time,
since P03 adds the sample data that later programs use. P14 needs an image file:
`java -cp ".;mysql-connector-j-9.1.0.jar" P14_ImageBlob photo.jpg`

**Eclipse / IntelliJ:** create a Java project, copy these files into `src`, and add the
connector jar to the build path (Eclipse) or as a library (IntelliJ).

## Common errors

| Error | Fix |
|---|---|
| `ClassNotFoundException: com.mysql.cj.jdbc.Driver` | The connector jar is not on the classpath (`-cp`). |
| `Access denied for user 'root'@'localhost'` | Wrong password in `DBUtil.java`. |
| `Unknown database 'ajt_db'` | Run `setup.sql` first. |
| `Communications link failure` | The MySQL server is not running, or is not on port 3306. |
| `Duplicate entry ... for key 'PRIMARY'` | That roll number already exists. Use a different one. |
