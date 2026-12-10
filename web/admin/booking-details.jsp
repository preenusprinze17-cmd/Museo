<%@ page errorPage="/error.jsp" %>
<%@ page import="dao.*, dto.*, util.Html" %>
<% String pageTitle = "Booking details"; %>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<%
    int bookingId = 0;
    try { bookingId = Integer.parseInt(request.getParameter("id")); } catch (Exception ex) { bookingId = 0; }
    BookingRow b = new BookingDAO().find(bookingId);
    if (b == null) {
%>
<div class="panel"><h1>Booking not found</h1>
    <p><a class="btn btn-primary" href="<%= ctx %>/admin/bookings.jsp">All bookings</a></p></div>
<% } else { %>
<h1>Booking #<%= b.id %></h1>
<hr class="gold-rule">
<div class="panel">
    <span class="badge <%= Html.badge(b.bookingStatus) %>"><%= Html.esc(b.bookingStatus) %></span>
    <span class="badge <%= Html.badge(b.paymentStatus) %>"><%= Html.esc(Html.payText(b.paymentStatus)) %></span>
    <dl class="ticket" style="border:0;padding:0;display:grid;grid-template-columns:max-content 1fr;gap:8px 24px;margin:16px 0 0">
        <dt class="muted">Customer</dt><dd style="margin:0"><%= Html.esc(b.customerName) %> (<%= Html.esc(b.customerEmail) %>)</dd>
        <dt class="muted">Museum</dt><dd style="margin:0"><%= Html.esc(b.museumName) %></dd>
        <dt class="muted">Show</dt><dd style="margin:0"><%= Html.esc(b.showName) %></dd>
        <dt class="muted">Visit</dt><dd style="margin:0"><%= Html.esc(b.dateText()) %>, <%= Html.esc(b.timeText()) %></dd>
        <dt class="muted">Tickets</dt><dd style="margin:0"><%= b.totalQty %> (Adult <%= b.adultQty %>, Child <%= b.childQty %>, Student <%= b.studentQty %>, Senior <%= b.seniorQty %>)</dd>
        <dt class="muted">Total</dt><dd style="margin:0">Rs. <%= b.totalAmount %></dd>
        <dt class="muted">Payment method</dt><dd style="margin:0"><%= Html.esc(b.paymentMethod) %> (simulated, no real transaction)</dd>
        <dt class="muted">Booked on</dt><dd style="margin:0"><%= Html.esc(b.createdAt) %></dd>
    </dl>
</div>
<p><a class="btn btn-outline" href="<%= ctx %>/admin/bookings.jsp">Back to bookings</a></p>
<% } %>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
