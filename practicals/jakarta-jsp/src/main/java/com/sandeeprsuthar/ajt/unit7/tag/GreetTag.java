package com.sandeeprsuthar.ajt.unit7.tag;

import jakarta.servlet.jsp.JspException;
import jakarta.servlet.jsp.tagext.SimpleTagSupport;

import java.io.IOException;
import java.time.LocalTime;

/**
 * J12 - Custom tag  <ajt:greet name="Sandeep"/>
 * Prints "Good morning/afternoon/evening, name" based on the server time.
 *
 * A tag handler extends SimpleTagSupport, has a setter for every attribute and
 * overrides doTag(). It is registered in WEB-INF/tlds/ajt.tld.
 *
 * @author sandeeprsuthar
 */
public class GreetTag extends SimpleTagSupport {

    private String name = "Guest";

    public void setName(String name) { this.name = name; }        // called for attribute name="..."

    @Override
    public void doTag() throws JspException, IOException {
        int h = LocalTime.now().getHour();
        String g = h < 12 ? "Good morning" : h < 17 ? "Good afternoon" : "Good evening";
        getJspContext().getOut().write(g + ", " + escape(name) + "!");
    }

    static String escape(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}
