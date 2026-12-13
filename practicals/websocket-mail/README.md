# Unit 8: Jakarta EE WebSocket and Jakarta Mail API

**Author:** sandeeprsuthar

A Maven web application (Jakarta WebSocket 2.1, Jakarta Mail 2.1, Servlet 6.0, JSP/JSTL, `jakarta.*` packages)
with 8 practicals from basic to real world. It covers the whole unit and lab experiments **11** (group chat with
WebSocket) and **12** (adding Jakarta Mail to an existing web application). Data is stored in **MySQL**.

E-mail works **without an e-mail account** out of the box (console mode). Switch to real sending
in one line when you are ready (see Step 1b below).

## Practicals

### WebSocket - two-way communication channel

| # | Practical | URL | What it shows | Level |
|---|---|---|---|---|
| W01 | Echo endpoint | `/w01-echo.jsp` | `@ServerEndpoint`, `@OnOpen`, `@OnMessage`, `@OnClose`, `@OnError`, JavaScript `WebSocket`, close codes | Basic |
| W02 | Live cricket score | `/w02-live-score.jsp` | Server push, broadcast to every viewer, `getAsyncRemote()`, scheduled timer, auto-reconnect | Intermediate |
| W03 | **Group chat (Lab 11)** | `/w03-chat.jsp` | Rooms with `@PathParam`, **Encoder/Decoder**, JSON, online list, "is typing", private messages, history in MySQL, flood limit | Advanced |
| W04 | Live classroom poll | `/w04-poll.jsp` | `ServerEndpointConfig.Configurator`, `HttpSession` inside an endpoint, one vote per browser, live bars | Real world |

### Jakarta Mail

| # | Practical | URL | What it shows | Level |
|---|---|---|---|---|
| M01 | Contact form | `/m01/contact` | `Session`, `MimeMessage`, `Transport`, plain text, Reply-To, spam honeypot, header-injection check | Basic |
| M02 | Fee receipt e-mail | `/m02/receipt` | HTML + plain-text alternative, **attachments** (`MimeMultipart`), **CC** and **BCC** | Intermediate |
| M03 | **Sign-up with e-mail verification (Lab 12)** | `/m03/register` | Mail added to the app's accounts: secure one-time link, 24 h expiry, background sending, login only after verification | Advanced |
| M04 | Forgot password with OTP | `/m04/forgot` | 6-digit OTP (hashed), 10-minute expiry, 3 attempts, rate limit, "password changed" alert | Real world |
| - | Outbox | `/mail/outbox` | Every e-mail the app built; reads the MIME message back (parsing) and downloads it as `.eml` | Tool |

**Demo login** (created by `setup.sql`): `sandeep@example.com / Java@123`. Register more users in M03.

### Real-world scenarios
- **W02**: live sports scores, stock tickers, delivery tracking
- **W03**: WhatsApp-style group chat with rooms, online users and private messages
- **W04**: Mentimeter/Slido-style classroom voting
- **M01**: the "Contact us" page of a college website
- **M02**: the fee receipt a payment portal e-mails you, with a copy to your parent and the accounts office
- **M03**: "please verify your e-mail" after signing up to any website
- **M04**: "forgot password?" with a one-time code, as used by banks and portals

### Try it like a real user
1. Open **W03** in two different browsers (or one normal and one private window), join `#general` with two names and chat.
2. Open **W02** in two windows: both scores change at the same moment.
3. Register in **M03**, open the **Outbox**, open the newest e-mail and click **Verify my e-mail**. Then log in.
   The member page links to the chat with your name filled in, and the poll shows your name when you vote.

## Project structure

```
unit-8-websocket-mail/
├── pom.xml                         WebSocket 2.1 (provided), Jakarta Mail 2.1 + Angus, JSTL 3.0, MySQL driver
├── database/setup.sql              creates database ajt_unit8 with demo data
└── src/main/
    ├── java/com/sandeeprsuthar/ajt/unit8/
    │   ├── websocket/  EchoEndpoint, LiveScoreEndpoint, ChatEndpoint, LivePollEndpoint,
    │   │               ChatMessageEncoder, ChatMessageDecoder, HttpSessionConfigurator
    │   ├── mail/       MailService (the only class that uses Jakarta Mail), Email (builder)
    │   ├── servlet/    M01 ... M04 servlets, OutboxServlet
    │   ├── dao/        ChatDAO, PollDAO, UserDAO, MailLogDAO
    │   ├── model/      ChatMessage, AppUser
    │   └── util/       DBUtil, PasswordUtil (PBKDF2), TokenUtil, Json, AppLifecycleListener
    ├── resources/
    │   ├── db.properties           MySQL URL, user and password
    │   └── mail.properties         console/smtp mode, SMTP server, sender
    └── webapp/
        ├── index.jsp, w01 ... w04 pages, js/chat.js, js/ws-url.js, css/style.css
        └── WEB-INF/views/          mail and outbox pages
```

WebSocket URLs: `ws://localhost:8080/unit8-websocket-mail/ws/echo`, `/ws/live-score`, `/ws/chat/{room}?user=name`, `/ws/poll`

The application opens at **http://localhost:8080/unit8-websocket-mail/**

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

### Step 1b - E-mail settings (optional)

`src/main/resources/mail.properties` starts in **console mode** (`mail.mode=console`). E-mails are built with
Jakarta Mail but not sent. Every e-mail is saved in the `mail_log` table, and the **Outbox** page
(`/mail/outbox`) shows it: HTML preview, attachments, links and OTP codes. You need no e-mail account for the practicals.

To send real e-mails with Gmail:

1. Turn on **2-Step Verification** for your Google account.
2. Create an **App password**: Google Account > Security > 2-Step Verification > App passwords. You get a 16-character password.
3. In `mail.properties` set:
   ```
   mail.mode=smtp
   mail.username=your.name@gmail.com
   mail.from=your.name@gmail.com
   ```
4. Put the app password in an environment variable instead of the file, so it never reaches GitHub:
   - Windows (Command Prompt): `setx AJT_MAIL_PASSWORD "abcdabcdabcdabcd"`, then restart IntelliJ/NetBeans
   - macOS/Linux: `export AJT_MAIL_PASSWORD=abcdabcdabcdabcd` (in the terminal that starts Tomcat or the IDE)

   (Or type it in `mail.password=`, but then **do not commit** that file.)
5. Restart Tomcat. The Outbox still keeps a copy and shows `SENT` or `FAILED` with the reason.

Outlook / Office 365: `mail.smtp.host=smtp.office365.com`, port `587`. Your college may block SMTP from its
network; if sending times out, try from home or a phone hotspot.

**WebSocket note:** Tomcat 10.1 already contains the WebSocket implementation, so nothing extra is needed. Use
**two different browsers** (or a private window) to chat with yourself, because tabs of one browser share the
same session.


## Step 2 - Run in IntelliJ IDEA

### Option A: IntelliJ IDEA with an Ultimate subscription (built-in Tomcat support)
Students and teachers can get Ultimate free with a JetBrains educational licence.

1. **File > Open**, select this folder (the one containing `pom.xml`) and click **Open**.
   When asked, choose **Trust Project**. Wait until Maven finishes downloading (progress bar at the bottom).
2. **File > Project Structure > Project**: set **SDK** to JDK 17 or 21.
3. **Run > Edit Configurations > + > Tomcat Server > Local**.
4. Next to **Application server** click **Configure...**, choose your Tomcat 10.1 folder, click **OK**.
5. Open the **Deployment** tab, click **+ > Artifact...** and choose **unit8-websocket-mail:war exploded**.
6. Set **Application context** to `/unit8-websocket-mail`.
7. Back on the **Server** tab, set **URL** to `http://localhost:8080/unit8-websocket-mail/`.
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
5. **Deployment directory**: choose `src/main/webapp`. **Context path**: `/unit8-websocket-mail`.
6. Click **OK** and **Run**. Open `http://localhost:8080/unit8-websocket-mail/`.

**B2. Build a WAR and copy it into Tomcat**
1. Open the **Maven** tool window (right side), expand **Lifecycle** and double-click **clean**, then **package**.
2. Copy `target/unit8-websocket-mail.war` into Tomcat's `webapps` folder.
3. Start Tomcat: `bin\startup.bat` on Windows or `bin/startup.sh` on Linux/macOS.
4. Open `http://localhost:8080/unit8-websocket-mail/`. To update, package again and replace the WAR.

## Step 3 - Run in Apache NetBeans

1. **Tools > Servers > Add Server... > Apache Tomcat or TomEE > Next**.
   Browse to your Tomcat 10.1 folder, enter any username/password for the manager
   (for example `admin` / `admin`), tick **Create user if it does not exist**, then **Finish**.
2. **File > Open Project**, select this folder (NetBeans recognises `pom.xml`) and click **Open Project**.
   Wait until the dependencies have downloaded.
3. Right-click the project > **Properties > Run**:
   - **Server**: Apache Tomcat or TomEE (the one you added)
   - **Jakarta EE Version**: Jakarta EE 10 Web
   - **Context Path**: `/unit8-websocket-mail`
4. Right-click the project > **Properties > Build > Compile**: make sure **Java Platform** is JDK 17 or 21.
5. Right-click the project > **Run** (or press F6). NetBeans builds the WAR, starts Tomcat, deploys
   the app and opens `http://localhost:8080/unit8-websocket-mail/`.
6. After changing Java code, click **Run** again. JSP changes are picked up on save.

## Step 4 - Run from the command line (optional)

```
mvn clean package
copy target\unit8-websocket-mail.war C:\tomcat-10.1\webapps\        (Windows)
cp target/unit8-websocket-mail.war ~/tomcat-10.1/webapps/           (Linux/macOS)
```
Then start Tomcat and open `http://localhost:8080/unit8-websocket-mail/`.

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
| WebSocket: `Error during WebSocket handshake: 404` | Wrong context path in the URL, or Tomcat 9. The endpoint URL is `ws://localhost:8080/unit8-websocket-mail/ws/...` |
| Chat closes at once with code 1008 | The name is already used in that room, or the name/room is invalid. The reason is shown in an alert |
| `AuthenticationFailedException: 535 ... Username and Password not accepted` | Gmail needs an **App password**, not your normal password (Step 1b) |
| `MailConnectException: Couldn't connect to host` | Wrong host/port, or the network blocks SMTP port 587. Check `mail.properties` or try another network |
| No verification e-mail in console mode | It is in the **Outbox** (`/mail/outbox`). Background e-mails appear about a second later, so refresh |
| Changes do not appear | Rebuild/redeploy the project; for a WAR, replace it in `webapps` |
| Tomcat console shows garbled characters on Windows | Cosmetic only; the web pages use UTF-8 |

## Uploading to GitHub

This folder has its own `.gitignore`, which keeps build output (`target/`) and IDE files out of Git.
Upload this whole folder (including `pom.xml`, `database/` and `src/`). Anyone can then clone it,
open it in IntelliJ or NetBeans, and Maven will download every library.
