package com.sandeeprsuthar.ajt.unit8.servlet;

import com.sandeeprsuthar.ajt.unit8.mail.Email;
import com.sandeeprsuthar.ajt.unit8.mail.MailService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

import static com.sandeeprsuthar.ajt.unit8.util.TokenUtil.html;

/**
 * M02 - Real world: e-mail a FEE RECEIPT.
 *
 * Shows the advanced parts of Jakarta Mail:
 *   - HTML body + plain-text alternative (multipart/alternative)
 *   - two attachments (a CSV receipt and a printable HTML receipt)  (multipart/mixed)
 *   - CC  : parent's e-mail (optional) - everybody sees it
 *   - BCC : accounts office - receives a copy, but the other recipients cannot see that
 *
 * @author sandeeprsuthar
 */
@WebServlet("/m02/receipt")
public class M02ReceiptServlet extends HttpServlet {

    static final Map<String, Integer> FEES = new LinkedHashMap<>();
    static {
        FEES.put("B.Tech IT - Semester 5 tuition", 62500);
        FEES.put("Hostel - Semester 5", 38000);
        FEES.put("Exam fee - Semester 5", 2400);
        FEES.put("Library fine", 150);
    }
    static final String ACCOUNTS = "accounts@example.com";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("fees", FEES);
        Web.view(req, resp, "m02-receipt.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String name = Web.param(req, "name"), enrollment = Web.param(req, "enrollment").toUpperCase(),
               email = Web.param(req, "email").toLowerCase(), parent = Web.param(req, "parentEmail").toLowerCase(),
               item = Web.param(req, "item"), mode = Web.param(req, "mode");

        Map<String, String> errors = new LinkedHashMap<>();
        if (!name.matches("[A-Za-z .]{2,60}")) errors.put("name", "2-60 letters");
        if (!enrollment.matches("\\d{2}[A-Z]{2}\\d{3}")) errors.put("enrollment", "Format like 22IT001");
        if (!Web.isEmail(email)) errors.put("email", "Enter a valid email");
        if (!parent.isEmpty() && !Web.isEmail(parent)) errors.put("parentEmail", "Enter a valid email or leave empty");
        if (!FEES.containsKey(item)) errors.put("item", "Choose what was paid");
        if (!mode.matches("UPI|Card|Net banking|Cash")) errors.put("mode", "Choose a payment mode");
        if (!errors.isEmpty()) {
            req.setAttribute("errors", errors);
            doGet(req, resp);
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        String receiptNo = "RCPT-" + now.format(DateTimeFormatter.ofPattern("yyMMdd-HHmmss"));
        String when = now.format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a"));
        int amount = FEES.get(item);
        String rupees = NumberFormat.getCurrencyInstance(new Locale("en", "IN")).format(amount);

        String table = "<table style='border-collapse:collapse;font-family:Arial,sans-serif;min-width:420px'>"
                + row("Receipt no.", receiptNo) + row("Date", when) + row("Student", name + " (" + enrollment + ")")
                + row("Paid for", item) + row("Payment mode", mode)
                + "<tr><th style='text-align:left;padding:8px;background:#dcfce7'>Amount paid</th><td style='padding:8px;background:#dcfce7'><b>" + html(rupees) + "</b></td></tr></table>";

        String htmlBody = "<div style='font-family:Arial,sans-serif'>"
                + "<h2 style='color:#1e3a8a;margin-bottom:4px'>Dharmsinh Desai University</h2><p style='margin-top:0;color:#6b7280'>Fee payment receipt</p>"
                + "<p>Dear " + html(name) + ", we have received your payment. Details:</p>" + table
                + "<p>The receipt is also attached as <b>CSV</b> and as a printable <b>HTML</b> file.</p>"
                + "<p style='color:#6b7280;font-size:12px'>Computer-generated receipt - no signature required.</p></div>";

        String text = "Fee payment receipt\n\nReceipt no. : " + receiptNo + "\nDate        : " + when + "\nStudent     : " + name + " (" + enrollment + ")\n"
                + "Paid for    : " + item + "\nMode        : " + mode + "\nAmount      : " + rupees + "\n";

        String csv = "receipt_no,date,enrollment,name,item,mode,amount\n"
                + String.join(",", receiptNo, csvCell(when), enrollment, csvCell(name), csvCell(item), mode, String.valueOf(amount)) + "\n";
        String printable = "<!DOCTYPE html><html><head><meta charset='UTF-8'><title>" + receiptNo + "</title></head><body>" + htmlBody + "</body></html>";

        Email mail = Email.to(email)
                .bcc(ACCOUNTS)
                .subject("Fee receipt " + receiptNo + " - " + rupees)
                .text(text)
                .html(htmlBody)
                .attach(receiptNo + ".csv", csv.getBytes(StandardCharsets.UTF_8), "text/csv; charset=UTF-8")
                .attach(receiptNo + ".html", printable.getBytes(StandardCharsets.UTF_8), "text/html; charset=UTF-8");
        if (!parent.isEmpty()) mail.cc(parent);

        MailService.Result r = MailService.get().send(mail);
        if (r.isOk()) Web.flash(req, "ok", "Receipt " + receiptNo + " e-mailed to " + email + (parent.isEmpty() ? "" : " (CC " + parent + ")") + " with BCC to accounts" + M01ContactServlet.modeNote(r));
        else Web.flash(req, "err", "Could not send the receipt: " + r.getError());
        Web.redirect(req, resp, "/m02/receipt");
    }

    private static String row(String k, String v) {
        return "<tr><th style='text-align:left;padding:8px;border-bottom:1px solid #e5e7eb'>" + html(k) + "</th><td style='padding:8px;border-bottom:1px solid #e5e7eb'>" + html(v) + "</td></tr>";
    }

    private static String csvCell(String s) {
        return "\"" + s.replace("\"", "\"\"") + "\"";
    }
}
