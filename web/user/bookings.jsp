<%@ page errorPage="/error.jsp" %>
<%@ page import="java.util.*, dao.*, dto.*, util.Html" %>
<% String pageTitle = "My bookings"; %>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<%
    int uid = (Integer) session.getAttribute("userId");
    List<BookingRow> bookings = new BookingDAO().listForUser(uid);   // only this user's bookings
%>
<h1>My bookings</h1>
<p class="muted">Your tickets and booking history.</p>
<br>
<% if (bookings.isEmpty()) { %>
    <div class="panel empty">You have no bookings yet. <a href="<%= ctx %>/user/shows.jsp">Browse shows</a></div>
<% } else { %>
<div class="table-wrap">
    <table class="table">
        <thead><tr><th>Booking ID</th><th>Museum</th><th>Show</th><th>Visit</th><th>Tickets</th><th>Total</th><th>Booking</th><th>Payment</th><th></th></tr></thead>
        <tbody>
<% for (BookingRow b : bookings) { %>
            <tr>
                <td>#<%= b.id %></td>
                <td><%= Html.esc(b.museumName) %></td>
                <td><%= Html.esc(b.showName) %></td>
                <td><%= Html.esc(b.dateText()) %><br><span class="muted"><%= Html.esc(b.timeText()) %></span></td>
                <td><%= b.totalQty %></td>
                <td>Rs. <%= b.totalAmount %></td>
                <td><span class="badge <%= Html.badge(b.bookingStatus) %>"><%= Html.esc(b.bookingStatus) %></span></td>
                <td><span class="badge <%= Html.badge(b.paymentStatus) %>"><%= Html.esc(Html.payText(b.paymentStatus)) %></span></td>
                <td><a class="btn btn-outline btn-sm" href="<%= ctx %>/user/booking-details.jsp?id=<%= b.id %>">Details</a></td>
            </tr>
<% } %>
        </tbody>
    </table>
</div>
<% } %>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
