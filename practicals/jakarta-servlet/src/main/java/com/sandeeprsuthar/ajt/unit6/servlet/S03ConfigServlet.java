package com.sandeeprsuthar.ajt.unit6.servlet;

import com.sandeeprsuthar.ajt.unit6.util.Html;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Collections;

/**
 * S03 - Intermediate: deployment descriptor (web.xml), init parameters and context parameters.
 *
 * This servlet has NO @WebServlet annotation - it is declared and mapped in web.xml.
 *
 *   Init parameters  (<init-param> inside <servlet>)  -> ServletConfig  -> only THIS servlet
 *   Context params   (<context-param> at the top)     -> ServletContext -> EVERY servlet, filter, JSP
 *
 * Changing these values needs only an edit to web.xml, not a recompile.
 *
 * @author sandeeprsuthar
 */
public class S03ConfigServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        ServletConfig config = getServletConfig();
        ServletContext ctx = getServletContext();

        StringBuilder init = new StringBuilder();
        for (String name : Collections.list(config.getInitParameterNames())) init.append(Html.row(name, config.getInitParameter(name)));

        StringBuilder context = new StringBuilder();
        for (String name : Collections.list(ctx.getInitParameterNames())) context.append(Html.row(name, ctx.getInitParameter(name)));

        int maxUpload = Integer.parseInt(config.getInitParameter("maxUploadMb"));
        String body = "<div class='card'><h1>S03 - web.xml, ServletConfig and ServletContext</h1>"
                + "<p>Servlet name from web.xml: <b>" + Html.esc(config.getServletName()) + "</b></p>"
                + "<h2>Init parameters (ServletConfig - this servlet only)</h2><table><tr><th>Name</th><th>Value</th></tr>" + init + "</table>"
                + "<h2>Context parameters (ServletContext - whole application)</h2><table><tr><th>Name</th><th>Value</th></tr>" + context + "</table>"
                + "<h2>Using them</h2><div class='msg info'>Welcome to the <b>" + Html.esc(ctx.getInitParameter("collegeName"))
                + "</b> portal. Help: " + Html.esc(ctx.getInitParameter("supportEmail"))
                + ". Uploads up to " + maxUpload + " MB (" + (maxUpload * 1024 * 1024) + " bytes). Theme: "
                + Html.esc(config.getInitParameter("theme")) + ".</div>"
                + "<h2>Other ServletContext information</h2><table>"
                + Html.row("Server", ctx.getServerInfo())
                + Html.row("Servlet API version", ctx.getMajorVersion() + "." + ctx.getMinorVersion())
                + Html.row("Context path", ctx.getContextPath())
                + Html.row("Real path of /css", String.valueOf(ctx.getRealPath("/css")))
                + Html.row("MIME type of report.pdf", ctx.getMimeType("report.pdf"))
                + "</table>"
                + "<pre>&lt;servlet&gt;\n  &lt;servlet-name&gt;S03Config&lt;/servlet-name&gt;\n  &lt;servlet-class&gt;...S03ConfigServlet&lt;/servlet-class&gt;\n"
                + "  &lt;init-param&gt;&lt;param-name&gt;theme&lt;/param-name&gt;&lt;param-value&gt;blue&lt;/param-value&gt;&lt;/init-param&gt;\n&lt;/servlet&gt;\n"
                + "&lt;servlet-mapping&gt;\n  &lt;servlet-name&gt;S03Config&lt;/servlet-name&gt;\n  &lt;url-pattern&gt;/s03/config&lt;/url-pattern&gt;\n&lt;/servlet-mapping&gt;</pre></div>";
        Html.page(req, resp, "S03 Configuration", body);
    }
}
