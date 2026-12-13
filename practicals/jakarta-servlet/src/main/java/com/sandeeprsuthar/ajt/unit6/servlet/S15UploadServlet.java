package com.sandeeprsuthar.ajt.unit6.servlet;

import com.sandeeprsuthar.ajt.unit6.dao.UploadDAO;
import com.sandeeprsuthar.ajt.unit6.util.Html;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * S15 - Advanced: file upload and download (resume / photo / marksheet).
 *
 * @MultipartConfig lets the servlet read  <form enctype="multipart/form-data">  with
 * request.getPart("file"). Real-world rules applied:
 *   - only PDF, JPG and PNG, at most 2 MB (checked again on the server, never trust the browser)
 *   - the file is saved under a random name OUTSIDE the web app (folder: ~/ajt-uploads),
 *     so it survives redeploys and cannot be executed by the server
 *   - users can download only their own files (/s15/file?id=)
 *
 * Login required (AuthenticationFilter on /s15/*).
 *
 * @author sandeeprsuthar
 */
@WebServlet({"/s15/upload", "/s15/file"})
@MultipartConfig(maxFileSize = 2 * 1024 * 1024, maxRequestSize = 3 * 1024 * 1024, fileSizeThreshold = 256 * 1024)
public class S15UploadServlet extends HttpServlet {

    private static final List<String> ALLOWED = Arrays.asList("application/pdf", "image/jpeg", "image/png");
    private final UploadDAO dao = new UploadDAO();
    private Path folder;

    @Override
    public void init() throws ServletException {
        folder = Paths.get(System.getProperty("user.home"), "ajt-uploads");
        try {
            Files.createDirectories(folder);
        } catch (IOException e) {
            throw new ServletException("Cannot create upload folder " + folder, e);
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String user = (String) req.getSession().getAttribute("enrollment");
        try {
            if (req.getServletPath().equals("/s15/file")) { download(req, resp, user); return; }

            StringBuilder rows = new StringBuilder();
            for (Map<String, Object> f : dao.byUser(user)) {
                rows.append(Html.rowRaw("<a href='" + req.getContextPath() + "/s15/file?id=" + f.get("id") + "'>" + Html.esc(f.get("original")) + "</a>",
                        Html.esc(f.get("type")), String.format("%.1f KB", (Long) f.get("size") / 1024.0), Html.esc(f.get("at"))));
            }
            Html.page(req, resp, "S15 Upload", "<div class='card'><h1>S15 - Upload documents</h1>"
                    + "<form method='post' enctype='multipart/form-data' action='" + req.getContextPath() + "/s15/upload'>"
                    + "<label>Document type</label><select name='docType'><option>Resume</option><option>Photo</option><option>Marksheet</option></select>"
                    + "<label>File (PDF, JPG or PNG, max 2 MB)</label><input type='file' name='file' accept='.pdf,.jpg,.jpeg,.png'>"
                    + "<button>Upload</button></form><h2>My files</h2><table><tr><th>File</th><th>Type</th><th>Size</th><th>Uploaded</th></tr>"
                    + (rows.length() == 0 ? "<tr><td colspan='4'>No files yet</td></tr>" : rows.toString()) + "</table>"
                    + "<p class='muted'>Saved in: " + Html.esc(folder) + "</p></div>");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String user = (String) req.getSession().getAttribute("enrollment");
        Part part;
        try {
            part = req.getPart("file");
        } catch (IllegalStateException e) {                              // size limit exceeded
            Html.flash(req, "File is larger than 2 MB", "err");
            resp.sendRedirect(req.getContextPath() + "/s15/upload");
            return;
        }
        if (part == null || part.getSize() == 0) {
            Html.flash(req, "Choose a file first", "err");
        } else if (!ALLOWED.contains(part.getContentType())) {
            Html.flash(req, "Only PDF, JPG and PNG are allowed (you sent " + part.getContentType() + ")", "err");
        } else {
            String original = Paths.get(part.getSubmittedFileName()).getFileName().toString();   // strip any folder names
            String ext = original.contains(".") ? original.substring(original.lastIndexOf('.')).toLowerCase() : "";
            String stored = UUID.randomUUID() + ext;
            try (InputStream in = part.getInputStream()) {
                Files.copy(in, folder.resolve(stored), StandardCopyOption.REPLACE_EXISTING);
            }
            try {
                dao.save(req.getParameter("docType") + " - " + original, stored, part.getContentType(), part.getSize(), user);
            } catch (SQLException e) {
                throw new ServletException(e);
            }
            Html.flash(req, "Uploaded " + original + " (" + part.getSize() / 1024 + " KB)", "ok");
        }
        resp.sendRedirect(req.getContextPath() + "/s15/upload");
    }

    private void download(HttpServletRequest req, HttpServletResponse resp, String user) throws IOException, SQLException {
        int id;
        try { id = Integer.parseInt(req.getParameter("id")); } catch (NumberFormatException e) { resp.sendError(400, "Bad file id"); return; }
        Map<String, Object> f = dao.find(id, user);                       // only the owner's files
        if (f == null) { resp.sendError(404, "File not found"); return; }
        Path p = folder.resolve((String) f.get("stored"));
        if (!Files.exists(p)) { resp.sendError(404, "File missing on disk"); return; }

        resp.setContentType((String) f.get("type"));
        resp.setContentLengthLong(Files.size(p));
        resp.setHeader("Content-Disposition", "inline; filename=\"" + ((String) f.get("original")).replace("\"", "") + "\"");
        try (OutputStream out = resp.getOutputStream()) {
            Files.copy(p, out);                                            // binary stream, not a Writer
        }
    }
}
