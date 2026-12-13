<%-- J03 - included at REQUEST time with <jsp:include>, receives a <jsp:param>. Author: sandeeprsuthar --%>
<%@ page contentType="text/html;charset=UTF-8" import="java.time.ZonedDateTime, java.time.ZoneId, java.time.format.DateTimeFormatter" %>
<div class="msg info">[Included by &lt;jsp:include&gt;] Time in <b>${param.city}</b>:
    <%= ZonedDateTime.now(ZoneId.of("Asia/Kolkata")).format(DateTimeFormatter.ofPattern("hh:mm:ss a, EEEE")) %></div>
