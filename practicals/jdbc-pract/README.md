# JDBC Practicals: Basic to Advanced

**Author:** sandeeprsuthar

16 Java programs that cover JDBC step by step, using **MySQL** and a sample `student` table.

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

`DBUtil.java` holds the connection details in one place. Programs 02 to 16 use it.

## Setup

1. **Install MySQL** (8.x recommended) and remember your root password.
2. **Create the database**, tables and stored procedures:
   ```
   mysql -u root -p < setup.sql
   ```
3. **Download the MySQL driver**: get `mysql-connector-j-<version>.jar` from
   https://dev.mysql.com/downloads/connector/j/ (choose "Platform Independent").
   Copy the jar into this folder. The repository's `.gitignore` keeps it out of Git.
4. **Set your password**: edit `USER` and `PASSWORD` in `DBUtil.java` and in `P01_TestConnection.java`.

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
