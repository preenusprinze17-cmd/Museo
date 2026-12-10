<%@ page errorPage="/error.jsp" %>
<%@ page import="java.util.*, dao.*, dto.*, util.Html" %>
<% String pageTitle = "Manage museums"; %>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<% List<MuseumRow> museums = new MuseumDAO().list(false); %>
<div class="actions" style="justify-content:space-between">
    <h1 style="margin:0">Museums</h1>
    <a class="btn btn-primary" href="<%= ctx %>/admin/museum-form.jsp">Add museum</a>
</div>
<br>
<% if (museums.isEmpty()) { %>
    <div class="panel empty">No museums yet. Add the first one.</div>
<% } else { %>
<div class="table-wrap">
    <table class="table">
        <thead><tr><th>ID</th><th>Name</th><th>Location</th><th>Hours</th><th>Status</th><th>Details</th><th>Actions</th></tr></thead>
        <tbody>
<% for (MuseumRow m : museums) { %>
            <tr>
                <td><%= m.id %></td>
                <td><%= Html.esc(m.name) %></td>
                <td><%= Html.esc(m.location) %></td>
                <td><%= Html.esc(m.openingHours) %></td>
                <td><span class="badge <%= m.active ? "badge-ok" : "badge-muted" %>"><%= m.active ? "Active" : "Archived" %></span></td>
                <td><details><summary>View</summary>
                    <p><%= Html.esc(m.description) %></p>
                    <p>Contact: <%= Html.esc(m.contact == null || m.contact.isEmpty() ? "-" : m.contact) %></p>
                    <p>Image: <%= Html.esc(m.imageUrl == null || m.imageUrl.isEmpty() ? "-" : m.imageUrl) %></p>
                </details></td>
                <td><div class="actions">
                    <a class="btn btn-outline btn-sm" href="<%= ctx %>/admin/museum-form.jsp?id=<%= m.id %>">Edit</a>
<% if (m.active) { %>
                    <form method="post" action="<%= ctx %>/admin/museum-action" onsubmit="return confirm('Archive this museum? It will be hidden from visitors, but booking history is kept.');">
                        <input type="hidden" name="action" value="archive"><input type="hidden" name="id" value="<%= m.id %>">
                        <button class="btn btn-danger btn-sm" type="submit">Archive</button>
                    </form>
<% } else { %>
                    <form method="post" action="<%= ctx %>/admin/museum-action">
                        <input type="hidden" name="action" value="restore"><input type="hidden" name="id" value="<%= m.id %>">
                        <button class="btn btn-outline btn-sm" type="submit">Restore</button>
                    </form>
<% } %>
                </div></td>
            </tr>
<% } %>
        </tbody>
    </table>
</div>
<% } %>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
