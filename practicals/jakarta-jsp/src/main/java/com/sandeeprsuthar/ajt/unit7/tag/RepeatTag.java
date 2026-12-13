package com.sandeeprsuthar.ajt.unit7.tag;

import jakarta.servlet.jsp.JspException;
import jakarta.servlet.jsp.tagext.JspFragment;
import jakarta.servlet.jsp.tagext.SimpleTagSupport;

import java.io.IOException;

/**
 * J12 - Custom tag WITH A BODY:  <ajt:repeat times="3" var="i"> ... ${i} ... </ajt:repeat>
 * Runs its body several times and exposes the counter as a page variable,
 * like a tiny <c:forEach>. getJspBody().invoke(null) evaluates the body.
 *
 * @author sandeeprsuthar
 */
public class RepeatTag extends SimpleTagSupport {

    private int times = 1;
    private String var = "i";

    public void setTimes(int times) { this.times = times; }
    public void setVar(String var) { this.var = var; }

    @Override
    public void doTag() throws JspException, IOException {
        JspFragment body = getJspBody();
        if (body == null) return;
        for (int i = 1; i <= Math.min(times, 100); i++) {
            getJspContext().setAttribute(var, i);
            body.invoke(null);                       // null = write to the current output
        }
        getJspContext().removeAttribute(var);
    }
}
