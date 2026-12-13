package com.sandeeprsuthar.ajt.unit7.tag;

import jakarta.servlet.jsp.JspException;
import jakarta.servlet.jsp.tagext.SimpleTagSupport;

import java.io.IOException;

/**
 * J12 - Custom tag  <ajt:mask value="9876543210" type="phone"/>
 * Hides personal data before showing it, as banks and payment apps do:
 *   phone   9876543210        -> 98******10
 *   email   sandeep@ddu.ac.in -> sa*****@ddu.ac.in
 *   aadhaar 123412341234      -> XXXX XXXX 1234
 *
 * @author sandeeprsuthar
 */
public class MaskTag extends SimpleTagSupport {

    private String value = "";
    private String type = "phone";

    public void setValue(String value) { this.value = value == null ? "" : value; }
    public void setType(String type) { this.type = type; }

    @Override
    public void doTag() throws JspException, IOException {
        String out;
        switch (type) {
            case "email":
                int at = value.indexOf('@');
                out = at <= 2 ? value : value.substring(0, 2) + "*".repeat(at - 2) + value.substring(at);
                break;
            case "aadhaar":
                out = value.length() == 12 ? "XXXX XXXX " + value.substring(8) : "invalid";
                break;
            default:
                out = value.length() < 4 ? value : value.substring(0, 2) + "*".repeat(value.length() - 4) + value.substring(value.length() - 2);
        }
        getJspContext().getOut().write(GreetTag.escape(out));
    }
}
