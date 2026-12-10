<%@ page errorPage="/error.jsp" %>
<%@ page import="java.util.*, dao.*, dto.*, util.Html" %>
<% String pageTitle = "All bookings"; %>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<%
    String fId = request.getParameter("bookingId");
    String fCustomer = request.getParameter("customer");
    String fMuseum = request.getParameter("museumId");
    String fShow = request.getParameter("showId");
    String fDate = request.getParameter("visitDate");
    String fBooking = request.getParameter("bookingStatus");
    String fPayment = request.getParameter("paymentStatus");

    List<MuseumRow> museums = new MuseumDAO().list(false);
    List<ShowRow> allShows = new ShowDAO().listAll();
    List<BookingRow> bookings = new BookingDAO().search(fId, fCustomer, fMuseum, fShow, fDate, fBooking, fPayment);
%>
<h1>All bookings</h1>
<form method="get" action="<%= ctx %>/admin/bookings.jsp" class="panel">
    <div class="filters">
        <div class="field"><label for="bookingId">Booking ID</label>
            <input type="text" id="bookingId" name="bookingId" value="<%= Html.esc(fId) %>"></div>
        <div class="field"><label for="customer">Customer name or email</label>
            <input type="text" id="customer" name="customer" value="<%= Html.esc(fCustomer) %>"></div>
        <div class="field"><label for="museumId">Museum</label>
            <select id="museumId" name="museumId"><option value="">All</option>
<% for (MuseumRow mu : museums) { %>
                <option value="<%= mu.id %>" <%= String.valueOf(mu.id).equals(fMuseum) ? "selected" : "" %>><%= Html.esc(mu.name) %></option>
<% } %>
            </select></div>
        <div class="field"><label for="showId">Show</label>
            <select id="showId" name="showId"><option value="">All</option>
<% for (ShowRow sh : allShows) { %>
                <option value="<%= sh.id %>" <%= String.valueOf(sh.id).equals(fShow) ? "selected" : "" %>><%= Html.esc(sh.name) %> (<%= Html.esc(sh.showDate) %>)</option>
<% } %>
            </select></div>
        <div class="field"><label for="visitDate">Visit date</label>
            <input type="date" id="visitDate" name="visitDate" value="<%= Html.esc(fDate) %>"></div>
        <div class="field"><label for="bookingStatus">Booking status</label>
            <select id="bookingStatus" name="bookingStatus"><option value="">All</option>
                <option value="CONFIRMED" <%= "CONFIRMED".equals(fBooking) ? "selected" : "" %>>Confirmed</option>
                <option value="CANCELLED" <%= "CANCELLED".equals(fBooking) ? "selected" : "" %>>Cancelled</option>
            </select></div>
        <div class="field"><label for="paymentStatus">Payment status</label>
            <select id="paymentStatus" name="paymentStatus"><option value="">All</option>
                <option value="TEST_PAID" <%= "TEST_PAID".equals(fPayment) ? "selected" : "" %>>Paid</option>
                <option value="TEST_REFUNDED" <%= "TEST_REFUNDED".equals(fPayment) ? "selected" : "" %>>Refunded</option>
            </select></div>
    </div>
    <div class="actions" style="margin-top:16px">
        <button class="btn btn-primary" type="submit">Search</button>
        <a class="btn btn-outline" href="<%= ctx %>/admin/bookings.jsp">Clear filters</a>
    </div>
</form>

<p class="muted"><%= bookings.size() %> booking(s) found.</p>
<% if (bookings.isEmpty()) { %>
    <div class="panel empty">No bookings match.</div>
<% } else { %>
<div class="table-wrap">
    <table class="table">
        <thead><tr><th>ID</th><th>Customer</th><th>Museum</th><th>Show</th><th>Visit date</th><th>Tickets</th><th>Total</th><th>Payment</th><th>Status</th><th>Booked on</th><th></th></tr></thead>
        <tbody>
<% for (BookingRow b : bookings) { %>
            <tr>
                <td>#<%= b.id %></td>
                <td><%= Html.esc(b.customerName) %><br><span class="muted"><%= Html.esc(b.customerEmail) %></span></td>
                <td><%= Html.esc(b.museumName) %></td>
                <td><%= Html.esc(b.showName) %></td>
                <td><%= Html.esc(b.dateText()) %></td>
                <td><%= b.totalQty %></td>
                <td>Rs. <%= b.totalAmount %></td>
                <td><span class="badge <%= Html.badge(b.paymentStatus) %>"><%= Html.esc(Html.payText(b.paymentStatus)) %></span></td>
                <td><span class="badge <%= Html.badge(b.bookingStatus) %>"><%= Html.esc(b.bookingStatus) %></span></td>
                <td><%= Html.esc(b.createdAt) %></td>
                <td><a class="btn btn-outline btn-sm" href="<%= ctx %>/admin/booking-details.jsp?id=<%= b.id %>">Details</a></td>
            </tr>
<% } %>
        </tbody>
    </table>
</div>
<% } %>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
