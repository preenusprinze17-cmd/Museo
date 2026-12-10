<%@ page errorPage="/error.jsp" %>
<%@ page import="java.util.*, dao.*, dto.*, util.Html" %>
<% String pageTitle = "Shows"; %>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<%
    Integer filterMuseum = null;
    try { filterMuseum = Integer.valueOf(request.getParameter("museum")); } catch (Exception ex) { filterMuseum = null; }
    List<MuseumRow> museums = new MuseumDAO().list(true);
    List<ShowRow> shows = new ShowDAO().listBookable(filterMuseum);
%>
<h1>Shows and exhibitions</h1>
<p class="muted">Upcoming shows. Shows are closed automatically after their date.</p>
<form method="get" action="<%= ctx %>/user/shows.jsp" class="panel filters">
    <div class="field">
        <label for="museum">Museum</label>
        <select id="museum" name="museum">
            <option value="">All museums</option>
<% for (MuseumRow mu : museums) { %>
            <option value="<%= mu.id %>" <%= (filterMuseum != null && filterMuseum == mu.id) ? "selected" : "" %>><%= Html.esc(mu.name) %></option>
<% } %>
        </select>
    </div>
    <div class="field"><button class="btn btn-primary" type="submit" style="margin-top:16px">Filter</button></div>
</form>
<% if (shows.isEmpty()) { %>
    <div class="panel empty">No upcoming shows found.</div>
<% } else { %>
<div class="grid">
<% for (ShowRow s : shows) { %>
<%@ include file="/WEB-INF/jspf/show-card.jspf" %>
<% } %>
</div>
<% } %>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
