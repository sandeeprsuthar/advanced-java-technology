<%--
    J02 - Scripting elements and comments.
      <%! ... %>   declaration : fields and methods of the generated servlet
      <%= ... %>   expression  : value written to the page (out.print)
      <%  ... %>   scriptlet   : Java statements inside _jspService()
    Comments:
      HTML  <!-- -->   sent to the browser (visible in View Source)
      JSP   <%-- --%>  removed during translation (never sent)
      Java  // or /* */ inside a scriptlet (never sent)
    Modern JSP replaces most scripting with EL and JSTL (J07, J09).
    Author: sandeeprsuthar
--%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%!
    // Declaration: a method shared by every request
    private long factorial(int n) {
        long f = 1;
        for (int i = 2; i <= n; i++) f *= i;
        return f;
    }

    private String grade(int marks) {
        return marks >= 85 ? "AA" : marks >= 70 ? "BB" : marks >= 50 ? "CC" : "FF";
    }
%>
<c:set var="pageTitle" value="J02 Scripting elements"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<!-- HTML comment: you can see me in View Source -->
<%-- JSP comment: removed before the page is sent --%>
<%
    // Scriptlet: read a parameter with plain Java
    int n = 6;
    try { n = Integer.parseInt(request.getParameter("n")); } catch (Exception e) { /* keep default */ }
    if (n < 1 || n > 20) n = 6;
%>
<div class="card">
    <h1>J02 - Declaration, expression, scriptlet, comments</h1>
    <form><label>Table of (1-20)</label><input name="n" value="<%= n %>" style="width:120px"> <button>Show</button></form>

    <h2>Expression: <code>&lt;%= factorial(<%= n %>) %&gt;</code> = <%= factorial(n) %></h2>

    <h2>Scriptlet loop: multiplication table of <%= n %></h2>
    <table style="width:auto">
    <% for (int i = 1; i <= 10; i++) { %>
        <tr><td><%= n %> &times; <%= i %></td><td><b><%= n * i %></b></td></tr>
    <% } %>
    </table>

    <h2>Scriptlet with if/else</h2>
    <%
        int[] marks = {91, 76, 58, 34};
        for (int m : marks) {
            if (m >= 50) {
    %>
                <span class="badge RESOLVED"><%= m %> &rarr; <%= grade(m) %> (pass)</span>
    <%      } else { %>
                <span class="badge CRITICAL"><%= m %> &rarr; <%= grade(m) %> (fail)</span>
    <%      }
        }
    %>

    <h2>Comments</h2>
    <table>
        <tr><th>Syntax</th><th>Reaches the browser?</th></tr>
        <tr><td><code>&lt;!-- HTML --&gt;</code></td><td>Yes (open View Source: it is above this card)</td></tr>
        <tr><td><code>&lt;%-- JSP --%&gt;</code></td><td>No</td></tr>
        <tr><td><code>// Java</code> inside <code>&lt;% %&gt;</code></td><td>No</td></tr>
    </table>
    <p class="muted">Rule of thumb: keep Java in servlets and beans. Scriptlets make pages hard to read and test;
        use EL (<code>${'${'}...}</code>) and JSTL tags instead.</p>
</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
