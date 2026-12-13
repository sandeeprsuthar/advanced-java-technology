# Unit 5: Introduction to MVC, Java EE and Jakarta EE Components

**Author:** sandeeprsuthar

A Maven web application (Jakarta EE 10, `jakarta.servlet.*`) with 8 practicals, from basic to real world:
JavaBean as the **model**, Servlet as the **controller**, JSP as the **view**, and the
**Decorator**, **MVC** and **Chain of Responsibility** design patterns. Data is stored in **MySQL**.

## Practicals

| # | Practical | URL | What it shows | Level |
|---|---|---|---|---|
| P01 | JavaBean as a model | `/p01-javabean.jsp` | Bean rules, `<jsp:useBean>`, `setProperty property="*"`, derived property, validation in the model | Basic |
| P02 | Model 1 vs Model 2 | `/p02-model1.jsp`, `/p02/emi` | The same loan EMI calculator written as one JSP and as MVC | Basic |
| P03 | MVC with MySQL | `/p03/students` | Controller + DAO + JSTL view; search and branch filter | Intermediate |
| P04 | MVC CRUD | `/p04/students` | Add, edit, delete, validation errors, duplicate check, Post/Redirect/Get, flash messages | Intermediate |
| P05 | Front Controller + Command | `/app/home` | One servlet handles `/app/*`, action map, view resolver: how Spring MVC works | Advanced |
| P06 | Decorator | `/p06/wall` | `HttpServletRequestWrapper` cleans input (XSS), `HttpServletResponseWrapper` adds a banner and masks words | Advanced |
| P07 | Chain of Responsibility | `/p07/secure/dashboard`, `/p07/register` | Filter chain (log &rarr; auth &rarr; admin) and a hand-written validation chain | Advanced |
| P08 | Capstone: help-desk tickets | `/p08/tickets` | MVC + DAO + routing chain (team and SLA) + decorator + login filter | Real world |

**Demo logins** (created by `setup.sql`): `admin / admin123` (ADMIN), `sandeep / java123` (USER), `l1agent / agent123` (AGENT)

### Real-world scenarios
- **P02** - bank loan EMI with a 12-month repayment schedule
- **P04** - college student records
- **P05** - online store catalogue
- **P06** - comment wall protected against script injection, with a profanity filter
- **P07** - login with roles, and sign-up rules
- **P08** - help desk: critical issues are escalated, hacked accounts go to the security team, payment
  problems go to billing; agents change status, users see only their own tickets, overdue tickets are flagged

## Project structure

```
unit-5-mvc-jakarta-ee/
├── pom.xml                         Maven build: Jakarta Servlet 6.0, JSP 3.1, JSTL 3.0, MySQL driver
├── database/setup.sql              creates database ajt_unit5 with sample data
└── src/main/
    ├── java/com/sandeeprsuthar/ajt/unit5/
    │   ├── model/       JavaBeans: StudentBean, Product, User, Ticket, WallPost, EmiCalculator
    │   ├── dao/         StudentDAO, ProductDAO, UserDAO, WallDAO, TicketDAO
    │   ├── controller/  servlets (controllers) incl. FrontController
    │   ├── filter/      SanitizeFilter, ResponseDecoratorFilter, RequestLogFilter, AuthFilter, AdminFilter
    │   ├── pattern/     request/response wrappers (Decorator), RegistrationHandler and TicketRouter (Chain)
    │   └── util/        DBUtil, PasswordUtil
    ├── resources/db.properties     MySQL URL, user and password
    └── webapp/
        ├── index.jsp, p01-javabean.jsp, p02-model1.jsp, error.jsp
        ├── css/style.css
        └── WEB-INF/
            ├── web.xml             filter order (the chain), error pages, session settings
            ├── jspf/               shared header and footer
            └── views/              JSP views (hidden from direct browser access)
```

The application opens at **http://localhost:8080/unit5-mvc/**

## Requirements

| Software | Version | Notes |
|---|---|---|
| JDK | 17 or 21 (11 is the minimum) | Tomcat 10.1 needs Java 11+ |
| Apache Tomcat | **10.1.x** | Must be 10 or newer: this code uses `jakarta.*`, which Tomcat 9 does not understand |
| MySQL | 8.x | MySQL Workbench is handy for running `setup.sql` |
| Maven | bundled with IntelliJ and NetBeans | Downloads all libraries from `pom.xml` automatically |
| IDE | IntelliJ IDEA or Apache NetBeans | Steps for both are below |

Download Tomcat 10.1 from https://tomcat.apache.org (choose **Core: zip**) and unzip it, for example to
`C:\tomcat-10.1` on Windows or `~/tomcat-10.1` on Linux/macOS.

## Step 1 - Create the database

1. Start MySQL.
2. Open `database/setup.sql` in MySQL Workbench and click **Execute** (the lightning icon),
   or run it from a terminal:
   ```
   mysql -u root -p < database/setup.sql
   ```
3. Open `src/main/resources/db.properties` and set `db.user` and `db.password` to your MySQL login.


## Step 2 - Run in IntelliJ IDEA

### Option A: IntelliJ IDEA with an Ultimate subscription (built-in Tomcat support)
Students and teachers can get Ultimate free with a JetBrains educational licence.

1. **File > Open**, select this folder (the one containing `pom.xml`) and click **Open**.
   When asked, choose **Trust Project**. Wait until Maven finishes downloading (progress bar at the bottom).
2. **File > Project Structure > Project**: set **SDK** to JDK 17 or 21.
3. **Run > Edit Configurations > + > Tomcat Server > Local**.
4. Next to **Application server** click **Configure...**, choose your Tomcat 10.1 folder, click **OK**.
5. Open the **Deployment** tab, click **+ > Artifact...** and choose **unit5-mvc:war exploded**.
6. Set **Application context** to `/unit5-mvc`.
7. Back on the **Server** tab, set **URL** to `http://localhost:8080/unit5-mvc/`.
   For "On 'Update' action" and "On frame deactivation" choose **Update classes and resources**
   (JSP changes then appear without restarting).
8. Click **OK**, then the green **Run** button. The browser opens the practical list.

### Option B: free IntelliJ IDEA
Running on Tomcat from inside the IDE is an Ultimate feature, so use one of these:

**B1. Smart Tomcat plugin**
1. **File > Settings > Plugins > Marketplace**, search **Smart Tomcat**, install it and restart the IDE.
2. Open the project as in Option A, steps 1-2.
3. **Run > Edit Configurations > + > Smart Tomcat**.
4. **Tomcat Server**: click **Configure** and choose your Tomcat 10.1 folder.
5. **Deployment directory**: choose `src/main/webapp`. **Context path**: `/unit5-mvc`.
6. Click **OK** and **Run**. Open `http://localhost:8080/unit5-mvc/`.

**B2. Build a WAR and copy it into Tomcat**
1. Open the **Maven** tool window (right side), expand **Lifecycle** and double-click **clean**, then **package**.
2. Copy `target/unit5-mvc.war` into Tomcat's `webapps` folder.
3. Start Tomcat: `bin\startup.bat` on Windows or `bin/startup.sh` on Linux/macOS.
4. Open `http://localhost:8080/unit5-mvc/`. To update, package again and replace the WAR.

## Step 3 - Run in Apache NetBeans

1. **Tools > Servers > Add Server... > Apache Tomcat or TomEE > Next**.
   Browse to your Tomcat 10.1 folder, enter any username/password for the manager
   (for example `admin` / `admin`), tick **Create user if it does not exist**, then **Finish**.
2. **File > Open Project**, select this folder (NetBeans recognises `pom.xml`) and click **Open Project**.
   Wait until the dependencies have downloaded.
3. Right-click the project > **Properties > Run**:
   - **Server**: Apache Tomcat or TomEE (the one you added)
   - **Jakarta EE Version**: Jakarta EE 10 Web
   - **Context Path**: `/unit5-mvc`
4. Right-click the project > **Properties > Build > Compile**: make sure **Java Platform** is JDK 17 or 21.
5. Right-click the project > **Run** (or press F6). NetBeans builds the WAR, starts Tomcat, deploys
   the app and opens `http://localhost:8080/unit5-mvc/`.
6. After changing Java code, click **Run** again. JSP changes are picked up on save.

## Step 4 - Run from the command line (optional)

```
mvn clean package
copy target\unit5-mvc.war C:\tomcat-10.1\webapps\        (Windows)
cp target/unit5-mvc.war ~/tomcat-10.1/webapps/           (Linux/macOS)
```
Then start Tomcat and open `http://localhost:8080/unit5-mvc/`.

## Troubleshooting

| Problem | Cause and fix |
|---|---|
| `ClassNotFoundException: jakarta.servlet...` or 404 for every page | You are using Tomcat 9 or older. Use **Tomcat 10.1** |
| `Communications link failure` | MySQL is not running, or the port in `db.properties` is not 3306 |
| `Access denied for user 'root'@'localhost'` | Wrong `db.password` in `db.properties` |
| `Unknown database 'ajt_...'` / `Table ... doesn't exist` | Run `database/setup.sql` |
| `Public Key Retrieval is not allowed` | Keep `allowPublicKeyRetrieval=true` in `db.url` (already set) |
| `The absolute uri: [jakarta.tags.core] cannot be resolved` | Maven did not download JSTL. In the Maven window click **Reload All Maven Projects**, then rebuild |
| `Address already in use: 8080` | Another Tomcat or program uses port 8080. Stop it, or change the port in Tomcat's `conf/server.xml` |
| Changes do not appear | Rebuild/redeploy the project; for a WAR, replace it in `webapps` |
| Tomcat console shows garbled characters on Windows | Cosmetic only; the web pages use UTF-8 |

## Uploading to GitHub

This folder has its own `.gitignore`, which keeps build output (`target/`) and IDE files out of Git.
Upload this whole folder (including `pom.xml`, `database/` and `src/`). Anyone can then clone it,
open it in IntelliJ or NetBeans, and Maven will download every library.
