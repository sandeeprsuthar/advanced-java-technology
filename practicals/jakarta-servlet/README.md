# Unit 6: Servlets

**Author:** sandeeprsuthar

A Maven web application (Jakarta Servlet 6.0, `jakarta.servlet.*`) with 17 practicals from basic to real world,
covering the whole Servlets unit and lab experiments **6** (student registration), **7** (session management)
and **8** (servlet filtering). Data is stored in **MySQL**. The servlets write their own HTML (that is
the point of this unit); Unit 7 moves the HTML into JSP.

## Practicals

| # | Practical | URL | What it shows | Level |
|---|---|---|---|---|
| S01 | Hello servlet | `/s01/hello` | `HttpServlet`, `@WebServlet`, `doGet`, `PrintWriter`, request parameter | Basic |
| S02 | Servlet life cycle | `/s02/lifecycle` | constructor, `init`, `service`, `destroy`, `loadOnStartup`, one object serving many threads | Basic |
| S03 | web.xml and parameters | `/s03/config` | Servlet declared in **web.xml**, init parameters (`ServletConfig`), context parameters (`ServletContext`) | Intermediate |
| S04 | Request information | `/s04/request-info` | URL parts, headers, multi-valued parameters, browser/device detection | Basic |
| S05 | GET vs POST | `/s05/bmi` | `doGet` and `doPost`, BMI calculator, when to use which | Basic |
| S06 | **Student registration (Lab 6)** | `/s06/register` | Every form control, validation, duplicate check, PBKDF2 password hash, MySQL insert | Intermediate |
| S07 | **Session management (Lab 7)** | `/s07/login` | `HttpSession` login, attributes, timeout, session-id change, "recently viewed", `invalidate()` | Intermediate |
| S08 | Cookies | `/s08/preferences` | Theme, language, "remember me", last visit, delete, `HttpOnly`, max-age | Intermediate |
| S09 | Hidden fields and URL rewriting | `/s09/apply` | 3-step internship form without server storage, `encodeURL()` | Intermediate |
| S10 | Variable scopes with a JavaBean | `/s10/scopes` | request vs session vs application scope | Intermediate |
| S11 | RequestDispatcher | `/s11/dispatch` | `forward()` vs `include()` vs `sendRedirect()` | Intermediate |
| S12 | Status codes, errors, headers | `/s12/status` | `sendError`, custom error pages, CSV download, `Refresh`, `503 + Retry-After`, no-cache | Advanced |
| S13 | Events and listeners | `/s13/listeners` | `ServletContextListener`, `HttpSessionListener`, attribute and request listeners | Advanced |
| S14 | **Servlet filters (Lab 8)** | `/s14/filters` | Encoding, logging, authentication, admin role and rate-limiting filters in a chain | Advanced |
| S15 | File upload and download | `/s15/upload` | `@MultipartConfig`, `Part`, type and size checks, safe storage, owner-only download | Advanced |
| S16 | College store cart | `/s16/shop` | Cart in the session, checkout in one database transaction with rollback, order history | Real world |
| S17 | JSON REST API | `/api/students`, `/api-demo.html` | JSON responses, status codes, CORS, rate limiting, JavaScript `fetch()` | Real world |

**Demo logins** (created by `setup.sql`): student `22IT001 / Student@123`, admin `ADMIN001 / Admin@123`. You can also register in S06.

### Real-world scenarios
- **S06/S07** - a college student portal: sign-up, login, dashboard and logout
- **S08** - website preferences remembered between visits
- **S09** - a multi-step internship application
- **S12** - export student data to Excel (CSV), an exam countdown, a maintenance page, a bank page that must never be cached
- **S13** - "users online" counter and slow-request monitoring
- **S14** - an admin area protected by login and role; a public API protected against abuse
- **S15** - resume, photo and marksheet uploads
- **S16** - a store cart where two buyers can never oversell the last item
- **S17** - a backend for a mobile app

## Project structure

```
unit-6-servlets/
├── pom.xml                       Jakarta Servlet 6.0 + MySQL driver
├── database/setup.sql            creates database ajt_unit6 with demo data
└── src/main/
    ├── java/com/sandeeprsuthar/ajt/unit6/
    │   ├── servlet/   S01 ... S17 servlets, ErrorHandlerServlet
    │   ├── filter/    EncodingFilter, LoggingFilter, AuthenticationFilter, AdminFilter, RateLimitFilter
    │   ├── listener/  AppContextListener, SessionTrackerListener, RequestStatsListener
    │   ├── model/     Student, CounterBean (JavaBeans)
    │   ├── dao/       StudentDAO, UploadDAO, ShopDAO
    │   └── util/      DBUtil, PasswordUtil (PBKDF2), Html, Json
    ├── resources/db.properties   MySQL URL, user and password
    └── webapp/
        ├── index.html, api-demo.html, css/style.css
        └── WEB-INF/web.xml       S03 servlet, context params, filter order, error pages, session config
```

Uploaded files (S15) are saved in a folder named `ajt-uploads` in your home directory.

The application opens at **http://localhost:8080/unit6-servlets/**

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
5. Open the **Deployment** tab, click **+ > Artifact...** and choose **unit6-servlets:war exploded**.
6. Set **Application context** to `/unit6-servlets`.
7. Back on the **Server** tab, set **URL** to `http://localhost:8080/unit6-servlets/`.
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
5. **Deployment directory**: choose `src/main/webapp`. **Context path**: `/unit6-servlets`.
6. Click **OK** and **Run**. Open `http://localhost:8080/unit6-servlets/`.

**B2. Build a WAR and copy it into Tomcat**
1. Open the **Maven** tool window (right side), expand **Lifecycle** and double-click **clean**, then **package**.
2. Copy `target/unit6-servlets.war` into Tomcat's `webapps` folder.
3. Start Tomcat: `bin\startup.bat` on Windows or `bin/startup.sh` on Linux/macOS.
4. Open `http://localhost:8080/unit6-servlets/`. To update, package again and replace the WAR.

## Step 3 - Run in Apache NetBeans

1. **Tools > Servers > Add Server... > Apache Tomcat or TomEE > Next**.
   Browse to your Tomcat 10.1 folder, enter any username/password for the manager
   (for example `admin` / `admin`), tick **Create user if it does not exist**, then **Finish**.
2. **File > Open Project**, select this folder (NetBeans recognises `pom.xml`) and click **Open Project**.
   Wait until the dependencies have downloaded.
3. Right-click the project > **Properties > Run**:
   - **Server**: Apache Tomcat or TomEE (the one you added)
   - **Jakarta EE Version**: Jakarta EE 10 Web
   - **Context Path**: `/unit6-servlets`
4. Right-click the project > **Properties > Build > Compile**: make sure **Java Platform** is JDK 17 or 21.
5. Right-click the project > **Run** (or press F6). NetBeans builds the WAR, starts Tomcat, deploys
   the app and opens `http://localhost:8080/unit6-servlets/`.
6. After changing Java code, click **Run** again. JSP changes are picked up on save.

## Step 4 - Run from the command line (optional)

```
mvn clean package
copy target\unit6-servlets.war C:\tomcat-10.1\webapps\        (Windows)
cp target/unit6-servlets.war ~/tomcat-10.1/webapps/           (Linux/macOS)
```
Then start Tomcat and open `http://localhost:8080/unit6-servlets/`.

## Troubleshooting

| Problem | Cause and fix |
|---|---|
| `ClassNotFoundException: jakarta.servlet...` or 404 for every page | You are using Tomcat 9 or older. Use **Tomcat 10.1** |
| `Communications link failure` | MySQL is not running, or the port in `db.properties` is not 3306 |
| `Access denied for user 'root'@'localhost'` | Wrong `db.password` in `db.properties` |
| `Unknown database 'ajt_...'` / `Table ... doesn't exist` | Run `database/setup.sql` |
| `Public Key Retrieval is not allowed` | Keep `allowPublicKeyRetrieval=true` in `db.url` (already set) |
| `Address already in use: 8080` | Another Tomcat or program uses port 8080. Stop it, or change the port in Tomcat's `conf/server.xml` |
| Changes do not appear | Rebuild/redeploy the project; for a WAR, replace it in `webapps` |
| Tomcat console shows garbled characters on Windows | Cosmetic only; the web pages use UTF-8 |

## Uploading to GitHub

This folder has its own `.gitignore`, which keeps build output (`target/`) and IDE files out of Git.
Upload this whole folder (including `pom.xml`, `database/` and `src/`). Anyone can then clone it,
open it in IntelliJ or NetBeans, and Maven will download every library.
