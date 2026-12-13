package com.sandeeprsuthar.ajt.unit6.servlet;

import com.sandeeprsuthar.ajt.unit6.util.Html;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * S12 - Custom error page, registered in web.xml with <error-page> for 400-503 and Throwable.
 * The container forwards here and sets request attributes describing the error.
 *
 * @author sandeeprsuthar
 */
@WebServlet("/error-handler")
public class ErrorHandlerServlet extends HttpServlet {

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Integer code = (Integer) req.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        String message = (String) req.getAttribute(RequestDispatcher.ERROR_MESSAGE);
        Throwable ex = (Throwable) req.getAttribute(RequestDispatcher.ERROR_EXCEPTION);
        String uri = (String) req.getAttribute(RequestDispatcher.ERROR_REQUEST_URI);

        String title;
        switch (code == null ? 500 : code) {
            case 400: title = "Bad request"; break;
            case 401: title = "Login required"; break;
            case 403: title = "Access denied"; break;
            case 404: title = "Page not found"; break;
            case 405: title = "Method not allowed"; break;
            case 429: title = "Too many requests"; break;
            default: title = "Something went wrong";
        }
        StringBuilder body = new StringBuilder("<div class='card'><h1>").append(code).append(" - ").append(title).append("</h1>")
                .append("<div class='msg err'>").append(Html.esc(message == null || message.isEmpty() ? title : message)).append("</div><table>")
                .append(Html.row("Requested URI", uri));
        if (ex != null) {
            Throwable root = ex;
            while (root.getCause() != null) root = root.getCause();
            body.append(Html.row("Exception", ex.getClass().getName())).append(Html.row("Root cause", root));
            log("Error " + code + " at " + uri, ex);              // full stack trace only in the server log
        }
        body.append("</table><p class='muted'>Served by ErrorHandlerServlet via &lt;error-page&gt; in web.xml. "
                + "Users never see a stack trace.</p><a class='btn' href='").append(req.getContextPath()).append("/'>Home</a></div>");
        if (code != null) resp.setStatus(code);
        Html.page(req, resp, code + " " + title, body.toString());
    }
}
