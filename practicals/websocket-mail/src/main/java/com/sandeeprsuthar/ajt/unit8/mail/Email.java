package com.sandeeprsuthar.ajt.unit8.mail;

import java.util.ArrayList;
import java.util.List;

/**
 * An e-mail to send, built with the Builder pattern:
 *
 *   Email.to("a@x.com").cc("b@x.com").subject("Hi").text("plain").html("<b>rich</b>")
 *        .attach("receipt.csv", bytes, "text/csv");
 *
 * @author sandeeprsuthar
 */
public class Email {

    /** A file attached to the e-mail. */
    public static class Attachment {
        private final String fileName, contentType;
        private final byte[] data;
        public Attachment(String fileName, byte[] data, String contentType) {
            this.fileName = fileName; this.data = data; this.contentType = contentType;
        }
        public String getFileName() { return fileName; }
        public byte[] getData() { return data; }
        public String getContentType() { return contentType; }
    }

    private String to, cc, bcc, replyTo, subject, text, html;
    private final List<Attachment> attachments = new ArrayList<>();

    private Email(String to) { this.to = to; }

    /** to: one address or several separated by commas */
    public static Email to(String to) { return new Email(to); }

    public Email cc(String cc) { this.cc = cc; return this; }
    public Email bcc(String bcc) { this.bcc = bcc; return this; }
    public Email replyTo(String replyTo) { this.replyTo = replyTo; return this; }
    public Email subject(String subject) { this.subject = subject; return this; }
    public Email text(String text) { this.text = text; return this; }
    public Email html(String html) { this.html = html; return this; }
    public Email attach(String fileName, byte[] data, String contentType) { attachments.add(new Attachment(fileName, data, contentType)); return this; }

    public String getTo() { return to; }
    public String getCc() { return cc; }
    public String getBcc() { return bcc; }
    public String getReplyTo() { return replyTo; }
    public String getSubject() { return subject; }
    public String getText() { return text; }
    public String getHtml() { return html; }
    public List<Attachment> getAttachments() { return attachments; }
}
