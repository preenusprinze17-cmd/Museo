<%@ page errorPage="/error.jsp" %>
<%@ page import="java.util.*, dao.*, dto.*, util.Html" %>
<% String pageTitle = "Museums"; %>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<% List<MuseumRow> museums = new MuseumDAO().list(true); %>
<h1>Available museums</h1>
<p class="muted">Museums added by the Museo team.</p>
<br>
<% if (museums.isEmpty()) { %>
    <div class="panel empty">No museums are available yet.</div>
<% } else { %>
<div class="grid">
<% for (MuseumRow m : museums) { %>
<%@ include file="/WEB-INF/jspf/museum-card.jspf" %>
<% } %>
</div>
<% } %>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
