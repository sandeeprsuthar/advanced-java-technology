<%--
    J12 - Introduction to tag library concepts: taglib directive, uri, prefix and TLD.
    Uses our own library (WEB-INF/tlds/ajt.tld) and a tag file (WEB-INF/tags/card.tag).
    Author: sandeeprsuthar
--%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ajt" uri="https://sandeeprsuthar.dev/ajt/tags" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<c:set var="pageTitle" value="J12 Custom tags"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<%-- accept only digits/dot, otherwise use a default amount --%>
<c:set var="fee" value="${empty param.fee or not param.fee.matches('[0-9]{1,10}([.][0-9]{1,2})?') ? 125000 : param.fee}"/>

<ui:card title="J12 - Custom tags and the TLD">
    <p><b><ajt:greet name="${empty param.name ? 'Sandeep' : param.name}"/></b></p>
    <form class="row"><div><label>Name</label><input name="name"></div><div><label>Amount</label><input name="fee" value="<c:out value='${fee}'/>"></div><div><button>Apply</button></div></form>
</ui:card>

<ui:card title="&lt;ajt:rupees&gt; - Indian number format and amount in words" color="#16a34a">
    <p><ajt:rupees amount="${fee}"/></p>
    <p><ajt:rupees amount="${fee}" words="true"/></p>
    <p><ajt:rupees amount="98765432.5" words="true"/></p>
</ui:card>

<ui:card title="&lt;ajt:mask&gt; - protect personal data" color="#dc2626">
    <table>
        <tr><td>Phone</td><td><ajt:mask value="9876543210"/></td></tr>
        <tr><td>Email</td><td><ajt:mask value="sandeep@ddu.ac.in" type="email"/></td></tr>
        <tr><td>Aadhaar</td><td><ajt:mask value="123412345678" type="aadhaar"/></td></tr>
    </table>
</ui:card>

<ui:card title="&lt;ajt:repeat&gt; - a tag with a body" color="#9333ea">
    <ajt:repeat times="5" var="star"><span style="font-size:${10 + star * 4}px">&#9733;</span></ajt:repeat>
    <p><ajt:repeat times="3" var="n">Round ${n} &middot; </ajt:repeat>done</p>
</ui:card>

<ui:card title="How the pieces connect">
<pre>&lt;%@ taglib prefix="ajt" uri="https://sandeeprsuthar.dev/ajt/tags" %&gt;
             │                       │
             │                       └── matched with &lt;uri&gt; in WEB-INF/tlds/ajt.tld
             └── you choose the prefix used in the page

&lt;ajt:greet name="Sandeep"/&gt;  ──TLD──▶  &lt;tag-class&gt;...GreetTag&lt;/tag-class&gt;
                                         setName("Sandeep"); doTag();</pre>
    <table>
        <tr><th>Term</th><th>Meaning</th></tr>
        <tr><td>taglib directive</td><td>declares a library for this page</td></tr>
        <tr><td>uri</td><td>unique name of the library; for JSTL 3.0: <code>jakarta.tags.core</code>, <code>jakarta.tags.fmt</code>, <code>jakarta.tags.functions</code>, <code>jakarta.tags.sql</code></td></tr>
        <tr><td>prefix</td><td>the short name used in tags (<code>c</code>, <code>fmt</code>, <code>ajt</code>...)</td></tr>
        <tr><td>TLD (.tld)</td><td>XML file describing the tags, handler classes and attributes</td></tr>
        <tr><td>tag handler</td><td>Java class (SimpleTagSupport) that does the work</td></tr>
        <tr><td>tag file (.tag)</td><td>a custom tag written in JSP syntax; no TLD needed (this card is one)</td></tr>
    </table>
</ui:card>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
