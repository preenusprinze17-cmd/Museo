<%@ page errorPage="/error.jsp" %>
<%@ page import="dao.*, util.Html" %>
<% String pageTitle = "Admin dashboard"; %>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<%
    int museumCount = new MuseumDAO().countActive();
    ShowDAO showDao = new ShowDAO();
    int activeShows = showDao.count("ACTIVE");
    int totalShows = showDao.count(null);
    BookingDAO bookingDao = new BookingDAO();
    int bookingCount = bookingDao.countAll();
    int ticketCount = bookingDao.ticketsBooked();
%>
<section class="hero">
    <h1>Welcome, <%= Html.esc(who) %></h1>
    <hr class="gold-rule">
    <p class="muted">Manage your museums, exhibitions, and bookings all in one place. Everything you need to manage Museo is right here...</p>
</section>

<h2>Overview</h2>
<div class="grid">
    <div class="stat"><strong><%= museumCount %></strong><span>Active museums</span></div>
    <div class="stat"><strong><%= totalShows %></strong><span>Shows in total (<%= activeShows %> active)</span></div>
    <div class="stat"><strong><%= bookingCount %></strong><span>Bookings</span></div>
    <div class="stat"><strong><%= ticketCount %></strong><span>Tickets booked (confirmed)</span></div>
</div>

<h2>Quick actions</h2>
<div class="actions">
    <a class="btn btn-primary" href="<%= ctx %>/admin/museum-form.jsp">Add Museum</a>
    <a class="btn btn-outline" href="<%= ctx %>/admin/museums.jsp">Manage Museums</a>
    <a class="btn btn-primary" href="<%= ctx %>/admin/show-form.jsp">Add Show</a>
    <a class="btn btn-outline" href="<%= ctx %>/admin/shows.jsp">Manage Shows</a>
    <a class="btn btn-outline" href="<%= ctx %>/admin/bookings.jsp">View Bookings</a>
</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
