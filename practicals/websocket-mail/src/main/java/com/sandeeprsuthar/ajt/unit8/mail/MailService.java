package com.sandeeprsuthar.ajt.unit8.mail;

import com.sandeeprsuthar.ajt.unit8.dao.MailLogDAO;
import jakarta.activation.DataHandler;
import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;
import jakarta.mail.util.ByteArrayDataSource;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Properties;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.logging.Logger;

/**
 * The ONE place in the application that talks to Jakarta Mail.
 *
 * Steps to send an e-mail with Jakarta Mail:
 *   1. Properties  - SMTP host, port, auth, STARTTLS
 *   2. Session     - Session.getInstance(props, authenticator)
 *   3. MimeMessage - from, to/cc/bcc, subject, body (text / HTML / attachments as MimeMultipart)
 *   4. Transport.send(message)
 *
 * In "console" mode step 4 is skipped: the message is still fully built (so you learn the API)
 * and saved in mail_log, where /mail/outbox shows it. Every e-mail is logged in both modes.
 *
 * @author sandeeprsuthar
 */
public final class MailService {

    public static final class Result {
        private final String status, error;
        private final int logId;
        Result(String status, int logId, String error) { this.status = status; this.logId = logId; this.error = error; }
        public String getStatus() { return status; }
        public int getLogId() { return logId; }
        public String getError() { return error; }
        public boolean isOk() { return !"FAILED".equals(status); }
    }

    private static final Logger LOG = Logger.getLogger(MailService.class.getName());
    private static final MailService INSTANCE = new MailService();

    private final Properties config = new Properties();
    private final Session session;
    private final String mode;
    private final MailLogDAO logDao = new MailLogDAO();
    private final ExecutorService pool = Executors.newFixedThreadPool(2, r -> {
        Thread t = new Thread(r, "mail-sender");
        t.setDaemon(true);
        return t;
    });

    public static MailService get() { return INSTANCE; }

    private MailService() {
        try (InputStream in = MailService.class.getClassLoader().getResourceAsStream("mail.properties")) {
            if (in != null) config.load(in);
        } catch (IOException e) {
            LOG.warning("Could not read mail.properties: " + e);
        }
        mode = "smtp".equalsIgnoreCase(config.getProperty("mail.mode", "console").trim()) ? "SMTP" : "CONSOLE";

        Properties props = new Properties();
        props.put("mail.smtp.host", config.getProperty("mail.smtp.host", "localhost"));
        props.put("mail.smtp.port", config.getProperty("mail.smtp.port", "587"));
        props.put("mail.smtp.auth", config.getProperty("mail.smtp.auth", "true"));
        props.put("mail.smtp.starttls.enable", config.getProperty("mail.smtp.starttls.enable", "true"));
        props.put("mail.smtp.ssl.protocols", "TLSv1.2 TLSv1.3");
        props.put("mail.smtp.connectiontimeout", "10000");             // never hang a request forever
        props.put("mail.smtp.timeout", "10000");
        props.put("mail.smtp.writetimeout", "10000");

        final String user = config.getProperty("mail.username", "");
        String envPassword = System.getenv("AJT_MAIL_PASSWORD");
        final String password = envPassword != null && !envPassword.isEmpty() ? envPassword : config.getProperty("mail.password", "");
        boolean auth = Boolean.parseBoolean(props.getProperty("mail.smtp.auth"));
        session = auth
                ? Session.getInstance(props, new Authenticator() {
                      @Override protected PasswordAuthentication getPasswordAuthentication() { return new PasswordAuthentication(user, password); }
                  })
                : Session.getInstance(props);
    }

    public String getMode() { return mode; }
    public String getAdminAddress() { return config.getProperty("mail.admin", "admin@example.com"); }
    public String getBaseUrl() { return config.getProperty("app.baseUrl", "http://localhost:8080/unit8-websocket-mail").replaceAll("/+$", ""); }

    /** Builds, sends (SMTP mode) and logs the e-mail. Never throws: problems are in the Result. */
    public Result send(Email email) {
        String raw = null, status, error = null;
        try {
            MimeMessage msg = build(email);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            msg.writeTo(out);
            raw = out.toString(StandardCharsets.UTF_8);
            if ("SMTP".equals(mode)) {
                Transport.send(msg);
                status = "SENT";
            } else {
                status = "LOGGED";
                LOG.info("[console mail] To: " + email.getTo() + " | Subject: " + email.getSubject());
            }
        } catch (MessagingException | IOException | IllegalArgumentException e) {
            status = "FAILED";
            error = e.getClass().getSimpleName() + ": " + e.getMessage();
            LOG.warning("Mail failed: " + error);
        }
        int id = logDao.log(email, mode, status, error, raw);
        return new Result(status, id, error);
    }

    /** Sends in a background thread so the web page does not wait for the SMTP server. */
    public CompletableFuture<Result> sendAsync(Email email) {
        return CompletableFuture.supplyAsync(() -> send(email), pool);
    }

    public void shutdown() { pool.shutdown(); }

    private MimeMessage build(Email e) throws MessagingException, UnsupportedEncodingException {
        if (e.getSubject() == null || e.getSubject().matches("(?s).*[\\r\\n].*"))
            throw new IllegalArgumentException("Subject must be one line");      // blocks header injection

        MimeMessage msg = new MimeMessage(session);
        msg.setFrom(new InternetAddress(config.getProperty("mail.from", "noreply@example.com"),
                config.getProperty("mail.fromName", "AJT Unit 8"), "UTF-8"));
        msg.setRecipients(Message.RecipientType.TO, InternetAddress.parse(e.getTo(), true));
        if (notBlank(e.getCc())) msg.setRecipients(Message.RecipientType.CC, InternetAddress.parse(e.getCc(), true));
        if (notBlank(e.getBcc())) msg.setRecipients(Message.RecipientType.BCC, InternetAddress.parse(e.getBcc(), true));
        if (notBlank(e.getReplyTo())) msg.setReplyTo(InternetAddress.parse(e.getReplyTo(), true));
        msg.setSubject(e.getSubject(), "UTF-8");
        msg.setSentDate(new Date());

        boolean hasHtml = notBlank(e.getHtml()), hasFiles = !e.getAttachments().isEmpty();
        if (!hasHtml && !hasFiles) {                                           // simplest case: plain text
            msg.setText(e.getText() == null ? "" : e.getText(), "UTF-8");
            return msg;
        }

        // multipart/alternative = the same content as plain text AND HTML; the mail app picks one
        MimeMultipart alternative = new MimeMultipart("alternative");
        MimeBodyPart textPart = new MimeBodyPart();
        textPart.setText(e.getText() != null ? e.getText() : "Please view this e-mail in an HTML-capable mail app.", "UTF-8");
        alternative.addBodyPart(textPart);
        if (hasHtml) {
            MimeBodyPart htmlPart = new MimeBodyPart();
            htmlPart.setContent(e.getHtml(), "text/html; charset=UTF-8");
            alternative.addBodyPart(htmlPart);
        }
        if (!hasFiles) {
            msg.setContent(alternative);
            return msg;
        }

        // multipart/mixed = body + attachments
        MimeMultipart mixed = new MimeMultipart("mixed");
        MimeBodyPart body = new MimeBodyPart();
        body.setContent(alternative);
        mixed.addBodyPart(body);
        for (Email.Attachment a : e.getAttachments()) {
            MimeBodyPart filePart = new MimeBodyPart();
            filePart.setDataHandler(new DataHandler(new ByteArrayDataSource(a.getData(), a.getContentType())));
            filePart.setFileName(a.getFileName());
            mixed.addBodyPart(filePart);
        }
        msg.setContent(mixed);
        return msg;
    }

    private static boolean notBlank(String s) { return s != null && !s.trim().isEmpty(); }
}
