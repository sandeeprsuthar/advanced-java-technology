package com.sandeeprsuthar.ajt.unit7.bean;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * J08 - Collection and Map management using a JavaBean in JSP (no scriptlets).
 *
 * A "reading list" kept in session scope:
 *   List<String>            books      - ordered list of book titles
 *   Map<String, Integer>    pagesRead  - title -> pages read so far
 *   Map<String, List<String>> byGenre  - grouped view (computed)
 *
 * Write-only "action" properties let the JSP change the collections with <jsp:setProperty>:
 *   <jsp:setProperty name="lib" property="addBook" param="title"/>   calls setAddBook(title)
 *
 * @author sandeeprsuthar
 */
public class LibraryBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private final List<String> books = new ArrayList<>();
    private final Map<String, Integer> pagesRead = new LinkedHashMap<>();
    private final Map<String, String> genre = new LinkedHashMap<>();
    private String pendingGenre = "General";
    private String pendingTitle;

    public LibraryBean() {
        add("Head First Java", "Programming", 120);
        add("Clean Code", "Programming", 40);
        add("Wings of Fire", "Biography", 210);
    }

    private void add(String title, String g, int pages) {
        if (title == null || title.trim().isEmpty() || books.contains(title.trim())) return;
        books.add(title.trim());
        pagesRead.put(title.trim(), pages);
        genre.put(title.trim(), g);
    }

    // ---------- read-only properties for EL ----------
    public List<String> getBooks() { return books; }
    public Map<String, Integer> getPagesRead() { return pagesRead; }
    public int getCount() { return books.size(); }
    public int getTotalPages() { return pagesRead.values().stream().mapToInt(Integer::intValue).sum(); }

    public Map<String, List<String>> getByGenre() {
        Map<String, List<String>> map = new TreeMap<>();
        for (String b : books) map.computeIfAbsent(genre.get(b), k -> new ArrayList<>()).add(b);
        return map;
    }

    // ---------- write-only "action" properties for <jsp:setProperty> ----------
    public void setGenre(String g) { if (g != null && !g.trim().isEmpty()) pendingGenre = g.trim(); }

    /** setProperty order follows the call order in the JSP, so genre is set first. */
    public void setAddBook(String title) {
        pendingTitle = title;
        add(title, pendingGenre, 0);
    }

    public void setRemoveBook(String title) {
        books.remove(title);
        pagesRead.remove(title);
        genre.remove(title);
    }

    /** Format "title|pages", e.g. "Clean Code|60". */
    public void setUpdatePages(String value) {
        if (value == null || !value.contains("|")) return;
        String[] p = value.split("\\|");
        try {
            int pages = Integer.parseInt(p[1].trim());
            if (pagesRead.containsKey(p[0]) && pages >= 0) pagesRead.put(p[0], pages);
        } catch (NumberFormatException ignored) {
            // invalid number: keep the old value
        }
    }

    public void setClear(String yes) { if ("yes".equals(yes)) { books.clear(); pagesRead.clear(); genre.clear(); } }

    public String getLastAdded() { return pendingTitle; }
}
