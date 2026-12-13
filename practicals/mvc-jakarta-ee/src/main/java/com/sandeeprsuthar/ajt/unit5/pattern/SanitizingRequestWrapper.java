package com.sandeeprsuthar.ajt.unit5.pattern;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * P06 - DECORATOR pattern on the request.
 *
 * HttpServletRequestWrapper is the Servlet API's built-in decorator: it implements
 * HttpServletRequest, holds the real request inside, and forwards every call to it.
 * We override only the parameter methods to ADD behaviour:
 *   - trim spaces and collapse repeated spaces
 *   - HTML-escape  < > " ' &  so a script typed into a form cannot run (XSS protection)
 *   - remove "javascript:" links
 *
 * The servlet that receives this request does not know it is wrapped and needs no change.
 *
 * Note: escaping on OUTPUT (<c:out>) is the main defence; sanitising INPUT like this is
 * an extra layer that also keeps stored data clean.
 *
 * @author sandeeprsuthar
 */
public class SanitizingRequestWrapper extends HttpServletRequestWrapper {

    public SanitizingRequestWrapper(HttpServletRequest request) {
        super(request);
    }

    @Override
    public String getParameter(String name) {
        return clean(super.getParameter(name));
    }

    @Override
    public String[] getParameterValues(String name) {
        String[] values = super.getParameterValues(name);
        if (values == null) return null;
        String[] out = new String[values.length];
        for (int i = 0; i < values.length; i++) out[i] = clean(values[i]);
        return out;
    }

    @Override
    public Map<String, String[]> getParameterMap() {
        Map<String, String[]> out = new LinkedHashMap<>();
        for (String name : super.getParameterMap().keySet()) out.put(name, getParameterValues(name));
        return Collections.unmodifiableMap(out);
    }

    /** Lets a page show what the user really typed (for teaching only). */
    public String getRawParameter(String name) {
        return super.getParameter(name);
    }

    public static String clean(String v) {
        if (v == null) return null;
        String s = v.trim().replaceAll("\\s+", " ").replaceAll("(?i)javascript:", "");
        StringBuilder sb = new StringBuilder();
        for (char c : s.toCharArray()) {
            switch (c) {
                case '<': sb.append("&lt;"); break;
                case '>': sb.append("&gt;"); break;
                case '"': sb.append("&quot;"); break;
                case '\'': sb.append("&#39;"); break;
                case '&': sb.append("&amp;"); break;
                default: sb.append(c);
            }
        }
        return sb.toString();
    }
}
