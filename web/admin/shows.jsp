<%@ page errorPage="/error.jsp" %>
<%@ page import="java.util.*, dao.*, dto.*, util.Html" %>
<% String pageTitle = "Manage shows"; %>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<% List<ShowRow> shows = new ShowDAO().listAll(); %>
<div class="actions" style="justify-content:space-between">
    <h1 style="margin:0">Shows</h1>
    <a class="btn btn-primary" href="<%= ctx %>/admin/show-form.jsp">Add show</a>
</div>
<p class="muted">Shows whose date has passed are closed automatically (status EXPIRED).</p>
<% if (shows.isEmpty()) { %>
    <div class="panel empty">No shows yet. Add a museum first, then add a show.</div>
<% } else { %>
<div class="table-wrap">
    <table class="table">
        <thead><tr><th>ID</th><th>Show</th><th>Museum</th><th>Date and time</th><th>Adult price</th><th>Tickets</th><th>Status</th><th>Actions</th></tr></thead>
        <tbody>
<% for (ShowRow s : shows) { %>
            <tr>
                <td><%= s.id %></td>
                <td><%= Html.esc(s.name) %></td>
                <td><%= Html.esc(s.museumName) %></td>
                <td><%= Html.esc(s.dateText()) %><br><span class="muted"><%= Html.esc(s.timeText()) %></span></td>
                <td>Rs. <%= s.priceAdult %></td>
                <td><%= s.booked %> booked / <%= s.capacity %><br><span class="muted"><%= s.available() %> available</span></td>
                <td><span class="badge <%= Html.badge(s.status) %>"><%= Html.esc(s.status) %></span></td>
                <td>
<% if ("ACTIVE".equals(s.status)) { %>
                    <div class="actions">
                        <a class="btn btn-outline btn-sm" href="<%= ctx %>/admin/show-form.jsp?id=<%= s.id %>">Edit</a>
                        <form method="post" action="<%= ctx %>/admin/show-action" onsubmit="return confirm('Cancel this show? All its bookings will be cancelled (test refund).');">
                            <input type="hidden" name="action" value="cancel"><input type="hidden" name="id" value="<%= s.id %>">
                            <button class="btn btn-danger btn-sm" type="submit">Cancel show</button>
                        </form>
                    </div>
<% } else { %>
                    <span class="muted">-</span>
<% } %>
                </td>
            </tr>
<% } %>
        </tbody>
    </table>
</div>
<% } %>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
