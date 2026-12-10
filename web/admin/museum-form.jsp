<%@ page errorPage="/error.jsp" %>
<%@ page import="dao.*, dto.*, util.Html" %>
<% String pageTitle = "Museum form"; %>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<%
    // After a failed save the servlet sends back what the admin typed ("m") and the error
    MuseumRow m = (MuseumRow) request.getAttribute("m");
    String formError = (String) request.getAttribute("error");
    if (m == null) {
        int editId = 0;
        try { editId = Integer.parseInt(request.getParameter("id")); } catch (Exception ex) { editId = 0; }
        if (editId > 0) { m = new MuseumDAO().find(editId); }
        if (m == null) { m = new MuseumRow(); }
    }
%>
<h1><%= m.id > 0 ? "Edit museum" : "Add museum" %></h1>
<hr class="gold-rule">
<% if (formError != null) { %><div class="notice notice-error"><%= Html.esc(formError) %></div><% } %>
<form method="post" action="<%= ctx %>/admin/museum-action" class="panel form-card">
    <input type="hidden" name="action" value="save">
    <input type="hidden" name="id" value="<%= m.id %>">

    <div class="field"><label for="name">Museum name</label>
        <input type="text" id="name" name="name" required minlength="2" maxlength="100" value="<%= Html.esc(m.name) %>"></div>

    <div class="field"><label for="description">Description</label>
        <textarea id="description" name="description" required minlength="10" maxlength="2000"><%= Html.esc(m.description) %></textarea></div>

    <div class="form-grid">
        <div class="field"><label for="location">Location / address</label>
            <input type="text" id="location" name="location" required minlength="3" maxlength="200" value="<%= Html.esc(m.location) %>"></div>
        <div class="field"><label for="openingHours">Opening hours</label>
            <input type="text" id="openingHours" name="openingHours" required minlength="3" maxlength="100" placeholder="09:00 - 17:00" value="<%= Html.esc(m.openingHours) %>"></div>
        <div class="field"><label for="contact">Contact (optional)</label>
            <input type="text" id="contact" name="contact" maxlength="100" value="<%= Html.esc(m.contact) %>"></div>
        <div class="field"><label for="imageUrl">Image URL (optional)</label>
            <input type="url" id="imageUrl" name="imageUrl" maxlength="500" placeholder="https://..." value="<%= Html.esc(m.imageUrl) %>"></div>
    </div>

    <div class="actions" style="margin-top:24px">
        <button class="btn btn-primary" type="submit">Save museum</button>
        <a class="btn btn-outline" href="<%= ctx %>/admin/museums.jsp">Cancel</a>
    </div>
</form>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
