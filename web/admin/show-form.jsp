<%@ page errorPage="/error.jsp" %>
<%@ page import="java.util.*, java.time.LocalDate, dao.*, dto.*, util.Html, util.Limits" %>
<% String pageTitle = "Show form"; %>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<%
    ShowRow s = (ShowRow) request.getAttribute("s");     // sent back by the servlet after an error
    String formError = (String) request.getAttribute("error");
    if (s == null) {
        int editId = 0;
        try { editId = Integer.parseInt(request.getParameter("id")); } catch (Exception ex) { editId = 0; }
        if (editId > 0) { s = new ShowDAO().find(editId); }
        if (s == null) { s = new ShowRow(); s.capacity = Limits.DEFAULT_CAPACITY; }
    }
    List<MuseumRow> museums = new MuseumDAO().list(true);
    boolean locked = s.id > 0 && s.booked > 0;      // bookings exist: museum, date and time are fixed
    String dis = locked ? "disabled" : "";
%>
<h1><%= s.id > 0 ? "Edit show" : "Add show" %></h1>
<hr class="gold-rule">
<% if (formError != null) { %><div class="notice notice-error"><%= Html.esc(formError) %></div><% } %>
<% if (locked) { %><div class="notice notice-test">This show already has <%= s.booked %> booked ticket(s), so its museum, date and time cannot be changed. You can still edit the description, price (for new bookings) and capacity (not below the booked tickets).</div><% } %>
<form method="post" action="<%= ctx %>/admin/show-action" class="panel form-card">
    <input type="hidden" name="action" value="save">
    <input type="hidden" name="id" value="<%= s.id %>">

    <div class="field"><label for="name">Show / exhibition name</label>
        <input type="text" id="name" name="name" required minlength="2" maxlength="100" value="<%= Html.esc(s.name) %>"></div>

    <div class="field"><label for="museumId">Museum</label>
        <select id="museumId" name="museumId" required <%= dis %>>
            <option value="">Choose a museum</option>
<% for (MuseumRow mu : museums) { %>
            <option value="<%= mu.id %>" <%= s.museumId == mu.id ? "selected" : "" %>><%= Html.esc(mu.name) %></option>
<% } %>
        </select></div>

    <div class="field"><label for="description">Description</label>
        <textarea id="description" name="description" required minlength="10" maxlength="2000"><%= Html.esc(s.description) %></textarea></div>

    <div class="field"><label for="imageUrl">Image URL (optional)</label>
        <input type="url" id="imageUrl" name="imageUrl" maxlength="500" placeholder="https://..." value="<%= Html.esc(s.imageUrl) %>">
        <p class="hint">A direct link to a picture of the show or exhibition.</p></div>

    <div class="form-grid">
        <div class="field"><label for="showDate">Show date</label>
            <input type="date" id="showDate" name="showDate" required min="<%= LocalDate.now() %>" value="<%= s.showDate == null ? "" : s.showDate.toString() %>" <%= dis %>></div>
        <div class="field"><label for="startTime">Start time</label>
            <input type="time" id="startTime" name="startTime" required value="<%= s.startTime == null ? "" : s.startTime.toString() %>" <%= dis %>></div>
        <div class="field"><label for="endTime">End time</label>
            <input type="time" id="endTime" name="endTime" required value="<%= s.endTime == null ? "" : s.endTime.toString() %>" <%= dis %>></div>
        <div class="field"><label for="priceAdult">Adult ticket price (Rs.)</label>
            <input type="number" id="priceAdult" name="priceAdult" required min="1" max="100000" step="0.01" value="<%= s.priceAdult == null ? "" : s.priceAdult.toString() %>">
            <p class="hint">Child is 50%, Student 75% and Senior 75% of this price (calculated automatically).</p></div>
        <div class="field"><label for="capacity">Ticket capacity (<%= Limits.MIN_CAPACITY %> to <%= Limits.MAX_CAPACITY %>)</label>
            <input type="number" id="capacity" name="capacity" required min="<%= Limits.MIN_CAPACITY %>" max="<%= Limits.MAX_CAPACITY %>" value="<%= s.capacity %>"></div>
    </div>

    <div class="actions" style="margin-top:24px">
        <button class="btn btn-primary" type="submit">Save show</button>
        <a class="btn btn-outline" href="<%= ctx %>/admin/shows.jsp">Cancel</a>
    </div>
</form>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
