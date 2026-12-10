<%@ page errorPage="/error.jsp" %>
<%@ page import="java.util.*, dao.*, dto.*, util.Html" %>
<% String pageTitle = "Museum details"; %>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<%
    int museumId = 0;
    try { museumId = Integer.parseInt(request.getParameter("id")); } catch (Exception ex) { museumId = 0; }
    MuseumRow museum = new MuseumDAO().find(museumId);
    if (museum == null || !museum.active) {
%>
<div class="panel"><h1>Museum not found</h1>
    <p><a class="btn btn-primary" href="<%= ctx %>/user/museums.jsp">Back to museums</a></p></div>
<% } else {
       List<ShowRow> shows = new ShowDAO().listBookable(museum.id);
%>
<h1><%= Html.esc(museum.name) %></h1>
<hr class="gold-rule">
<div class="panel">
<% if (museum.imageUrl != null && !museum.imageUrl.isEmpty()) { %>
    <img class="card-img" style="height:260px;border-radius:6px;margin-bottom:16px" src="<%= Html.esc(museum.imageUrl) %>" alt="<%= Html.esc(museum.name) %>" referrerpolicy="no-referrer"
         onerror="this.style.display='none'">
<% } %>
    <p><strong>Location:</strong> <%= Html.esc(museum.location) %></p>
    <p><strong>Opening hours:</strong> <%= Html.esc(museum.openingHours) %></p>
<% if (museum.contact != null && !museum.contact.isEmpty()) { %>
    <p><strong>Contact:</strong> <%= Html.esc(museum.contact) %></p>
<% } %>
    <p><%= Html.esc(museum.description) %></p>
</div>
<h2>Shows and exhibitions</h2>
<% if (shows.isEmpty()) { %>
    <div class="panel empty">No upcoming shows at this museum.</div>
<% } else { %>
<div class="grid">
<% for (ShowRow s : shows) { %>
<%@ include file="/WEB-INF/jspf/show-card.jspf" %>
<% } %>
</div>
<% } %>
<p><br><a class="btn btn-outline" href="<%= ctx %>/user/museums.jsp">Back to museums</a></p>
<% } %>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
