<%@ page errorPage="/error.jsp" %>
<%@ page import="java.util.*, dao.*, dto.*, util.Html" %>
<% String pageTitle = "Booking details"; %>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<%
    int uid = (Integer) session.getAttribute("userId");
    int bookingId = 0;
    try { bookingId = Integer.parseInt(request.getParameter("id")); } catch (Exception ex) { bookingId = 0; }
    BookingRow b = new BookingDAO().findForUser(bookingId, uid);   // returns null if it is not your booking
    if (b == null) {
%>
<div class="panel"><h1>Booking not found</h1>
    <p><a class="btn btn-primary" href="<%= ctx %>/user/bookings.jsp">My bookings</a></p></div>
<% } else { %>
<div class="ticket">
    <h2>Museo ticket &middot; Booking #<%= b.id %></h2>
    <span class="badge <%= Html.badge(b.bookingStatus) %>"><%= Html.esc(b.bookingStatus) %></span>
    <span class="badge <%= Html.badge(b.paymentStatus) %>"><%= Html.esc(Html.payText(b.paymentStatus)) %></span>
    <dl>
        <dt>Visitor</dt><dd><%= Html.esc(b.customerName) %></dd>
        <dt>Museum</dt><dd><%= Html.esc(b.museumName) %></dd>
        <dt>Show</dt><dd><%= Html.esc(b.showName) %></dd>
        <dt>Visit date</dt><dd><%= Html.esc(b.dateText()) %></dd>
        <dt>Time</dt><dd><%= Html.esc(b.timeText()) %></dd>
        <dt>Tickets</dt><dd><%= b.totalQty %> (Adult <%= b.adultQty %>, Child <%= b.childQty %>, Student <%= b.studentQty %>, Senior <%= b.seniorQty %>)</dd>
        <dt>Total amount</dt><dd>Rs. <%= b.totalAmount %></dd>
        <dt>Payment</dt><dd><%= Html.esc(b.paymentMethod) %></dd>
        <dt>Booked on</dt><dd><%= Html.esc(b.createdAt) %></dd>
    </dl>
</div>
<p class="no-print" style="margin-top:24px">
    <button class="btn btn-primary" type="button" onclick="window.print()">Print ticket</button>
    <a class="btn btn-outline" href="<%= ctx %>/user/bookings.jsp">My bookings</a>
</p>
<% } %>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
