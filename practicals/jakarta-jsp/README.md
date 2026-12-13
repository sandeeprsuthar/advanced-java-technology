# Unit 7: JSP and JSTL

**Author:** sandeeprsuthar

A Maven web application (Jakarta Servlet 6.0, JSP 3.1, JSTL 3.0, `jakarta.*` packages) with 14 practicals from
basic to real world. It covers the whole JSP and JSTL unit and lab experiments **9** (JSP with a JavaBean) and
**10** (a JSP MVC application where the user edits their own database record). Data is stored in **MySQL**.

## Practicals

| # | Practical | URL | What it shows | Level |
|---|---|---|---|---|
| J01 | JSP lifecycle | `/j01-lifecycle.jsp` | translation, compilation, `jspInit`, `_jspService`, `jspDestroy`, hit counter | Basic |
| J02 | Scripting elements | `/j02-scripting.jsp` | declaration `<%! %>`, expression `<%= %>`, scriptlet `<% %>`, JSP vs HTML comments | Basic |
| J03 | Directives and standard actions | `/j03-directives.jsp` | `page` (import, errorPage, isErrorPage), `include`, `taglib`, `<jsp:include>`, `<jsp:param>`, `<jsp:forward>` | Basic |
| J04 | Implicit objects | `/j04-implicit-objects.jsp` | all 9 implicit objects; the JSP is declared in **web.xml** so `config` has its own init parameter | Basic |
| J05 | **Course enrollment (Lab 9)** | `/j05-bean-form.jsp` | `<jsp:useBean>`, `setProperty property="*"`, `getProperty`, validation and fee calculation in the bean | Intermediate |
| J06 | The four scopes | `/j06-scopes.jsp` | page, request, session and application scope; forward vs redirect | Intermediate |
| J07 | Expression Language | `/j07-el.jsp` | dot and bracket syntax, nested beans, lists, maps, arrays, operators, `empty`, EL implicit objects | Intermediate |
| J08 | Collections and maps in a bean | `/j08-collections.jsp` | personal library: `List` and `Map` inside a session bean, grouping, statistics | Intermediate |
| J09 | JSTL core tags | `/j09-jstl-core.jsp` | `set`, `out`, `if`, `choose`, `forEach` (arrays, lists, maps), `forTokens`, `url`, `param`, `import`, `redirect`, `catch`, `remove` | Intermediate |
| J10 | JSTL formatting and functions | `/j10-jstl-fmt-fn.jsp` | fee receipt: currency, dates, four locales, `parseNumber`, `parseDate`, `fn:*` functions | Intermediate |
| J11 | JSTL SQL tags with MySQL | `/j11-jstl-sql.jsp` | `setDataSource`, `query`, `update`, `param`, `transaction` with commit and rollback | Advanced |
| J12 | Custom tags, TLD and tag files | `/j12-custom-tags.jsp` | `SimpleTagSupport`, attributes, body content, `.tld`, uri and prefix, a `.tag` file | Advanced |
| J13 | **MVC profile editor (Lab 10)** | `/j13/profile` | login, view and edit own record in MySQL, validation, change password | Real world |
| J14 | University result portal | `/j14/result` | marksheet with grades, SGPA, pass/fail rules and class ranking, using only EL and JSTL in the view | Real world |

**Demo logins for J13** (created by `setup.sql`): `sandeep / java123` and `priya / priya123`.

### Real-world scenarios
- **J05**: a short-term course enrollment form with discounts and add-ons
- **J08**: a reading tracker that groups books by genre
- **J10**: a fee receipt printed in Indian, US, German and Japanese formats
- **J11**: a small store's stock, where an order and the stock update succeed or fail together
- **J12**: Indian money format with the amount in words (as on cheques), and masking of phone, email and Aadhaar numbers
- **J13**: the "My profile" page of any portal. The user id comes from the session, so nobody can edit another person's row.
- **J14**: a semester result page with grades, SGPA, backlogs and rank

> J11 uses JSTL SQL tags because the syllabus asks for them. In real projects, database code belongs in a
> DAO called by a servlet, as in J13 and J14.

## Project structure

```
unit-7-jsp-jstl/
├── pom.xml                       Servlet 6.0, JSP 3.1, JSTL 3.0, MySQL driver
├── database/setup.sql            creates database ajt_unit7 with demo data
└── src/main/
    ├── java/com/sandeeprsuthar/ajt/unit7/
    │   ├── bean/        EnrollmentBean, StudentBean, LibraryBean, UserBean, ResultBean
    │   ├── controller/  ProfileController (J13), ResultController (J14)
    │   ├── dao/         ProfileDAO, ResultDAO
    │   ├── tag/         GreetTag, RupeesTag, MaskTag, RepeatTag (J12)
    │   ├── listener/    AppConfigListener (gives J11 the database settings)
    │   └── util/        DBUtil, PasswordUtil
    ├── resources/db.properties   MySQL URL, user and password
    └── webapp/
        ├── index.jsp, j01 ... j12 JSP pages, error.jsp, css/style.css
        └── WEB-INF/
            ├── web.xml           context params, J04 jsp-file servlet, jsp-config, error pages
            ├── tlds/ajt.tld      tag library descriptor (J12)
            ├── tags/card.tag     tag file (J12)
            ├── jspf/             header, footer and included fragments
            └── views/            J06, J13 and J14 views (hidden from direct access)
```

The application opens at **http://localhost:8080/unit7-jsp/**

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
5. Open the **Deployment** tab, click **+ > Artifact...** and choose **unit7-jsp:war exploded**.
6. Set **Application context** to `/unit7-jsp`.
7. Back on the **Server** tab, set **URL** to `http://localhost:8080/unit7-jsp/`.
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
5. **Deployment directory**: choose `src/main/webapp`. **Context path**: `/unit7-jsp`.
6. Click **OK** and **Run**. Open `http://localhost:8080/unit7-jsp/`.

**B2. Build a WAR and copy it into Tomcat**
1. Open the **Maven** tool window (right side), expand **Lifecycle** and double-click **clean**, then **package**.
2. Copy `target/unit7-jsp.war` into Tomcat's `webapps` folder.
3. Start Tomcat: `bin\startup.bat` on Windows or `bin/startup.sh` on Linux/macOS.
4. Open `http://localhost:8080/unit7-jsp/`. To update, package again and replace the WAR.

## Step 3 - Run in Apache NetBeans

1. **Tools > Servers > Add Server... > Apache Tomcat or TomEE > Next**.
   Browse to your Tomcat 10.1 folder, enter any username/password for the manager
   (for example `admin` / `admin`), tick **Create user if it does not exist**, then **Finish**.
2. **File > Open Project**, select this folder (NetBeans recognises `pom.xml`) and click **Open Project**.
   Wait until the dependencies have downloaded.
3. Right-click the project > **Properties > Run**:
   - **Server**: Apache Tomcat or TomEE (the one you added)
   - **Jakarta EE Version**: Jakarta EE 10 Web
   - **Context Path**: `/unit7-jsp`
4. Right-click the project > **Properties > Build > Compile**: make sure **Java Platform** is JDK 17 or 21.
5. Right-click the project > **Run** (or press F6). NetBeans builds the WAR, starts Tomcat, deploys
   the app and opens `http://localhost:8080/unit7-jsp/`.
6. After changing Java code, click **Run** again. JSP changes are picked up on save.

## Step 4 - Run from the command line (optional)

```
mvn clean package
copy target\unit7-jsp.war C:\tomcat-10.1\webapps\        (Windows)
cp target/unit7-jsp.war ~/tomcat-10.1/webapps/           (Linux/macOS)
```
Then start Tomcat and open `http://localhost:8080/unit7-jsp/`.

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
