package com.sandeeprsuthar.ajt.unit5.pattern;

import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.WriteListener;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletResponseWrapper;

import java.io.ByteArrayOutputStream;
import java.io.CharArrayWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;

/**
 * P06 - DECORATOR pattern on the response.
 *
 * Instead of sending the page straight to the browser, this wrapper collects it in
 * memory. After the servlet/JSP has finished, a filter can read the HTML, change it
 * (add a banner, mask words, compress it ...) and only then send it.
 *
 * @author sandeeprsuthar
 */
public class CapturingResponseWrapper extends HttpServletResponseWrapper {

    private final CharArrayWriter chars = new CharArrayWriter();
    private final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    private PrintWriter writer;
    private ServletOutputStream stream;

    public CapturingResponseWrapper(HttpServletResponse response) {
        super(response);
    }

    @Override
    public PrintWriter getWriter() {
        if (writer == null) writer = new PrintWriter(chars);
        return writer;
    }

    @Override
    public ServletOutputStream getOutputStream() {
        if (stream == null) {
            stream = new ServletOutputStream() {
                @Override public void write(int b) { bytes.write(b); }
                @Override public boolean isReady() { return true; }
                @Override public void setWriteListener(WriteListener listener) { }
            };
        }
        return stream;
    }

    // Do not let the real response commit or fix a length while we are still collecting
    @Override public void flushBuffer() { if (writer != null) writer.flush(); }
    @Override public void setContentLength(int len) { }
    @Override public void setContentLengthLong(long len) { }

    /** Everything the servlet/JSP wrote. */
    public String getCapturedText() {
        if (writer != null) writer.flush();
        return chars.size() > 0 ? chars.toString() : bytes.toString(StandardCharsets.UTF_8);
    }
}
