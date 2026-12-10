<%@ page errorPage="/error.jsp" %>
<%
    response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
    response.setHeader("Pragma", "no-cache");
    response.setDateHeader("Expires", 0);
%>
<%@ page errorPage="/error.jsp" %>
<%@ page import="java.util.*, dao.*, dto.*, util.Html" %>
<% String pageTitle = "Home"; %>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<%
    List<MuseumRow> museums = new MuseumDAO().list(true);
    List<ShowRow> shows = new ShowDAO().listBookable(null);
%>
<section class="hero">
    <h1>Welcome, <%= Html.esc(who) %></h1>
    <hr class="gold-rule">
    <p class="muted">We are delighted to have you here. Wander through our museums, discover exhibitions
       and shows that spark your curiosity, and reserve your tickets for an unforgettable visit.</p>
</section>

<h2>Where would you like to begin?</h2>
<div class="grid">
    <div class="card"><div class="card-body"><h3>Browse Museums</h3><p>See every museum, its location and opening hours.</p>
        <div class="actions"><a class="btn btn-outline btn-sm" href="<%= ctx %>/user/museums.jsp">Open</a></div></div></div>
    <div class="card"><div class="card-body"><h3>View Shows</h3><p>Upcoming exhibitions and shows with prices.</p>
        <div class="actions"><a class="btn btn-outline btn-sm" href="<%= ctx %>/user/shows.jsp">Open</a></div></div></div>
    <div class="card"><div class="card-body"><h3>Book Tickets</h3><p>Pick a show and choose your ticket categories.</p>
        <div class="actions"><a class="btn btn-primary btn-sm" href="<%= ctx %>/user/shows.jsp">Book now</a></div></div></div>
    <div class="card"><div class="card-body"><h3>My Bookings</h3><p>Your tickets and booking history.</p>
        <div class="actions"><a class="btn btn-outline btn-sm" href="<%= ctx %>/user/bookings.jsp">Open</a></div></div></div>
</div>

<h2>Featured museums</h2>
<% if (museums.isEmpty()) { %>
    <div class="panel empty">No museums have been added yet. Please check back soon.</div>
<% } else { %>
<div class="grid">
<%
    int shown = 0;
    for (MuseumRow m : museums) {
        if (shown++ == 3) break;
%>
<%@ include file="/WEB-INF/jspf/museum-card.jspf" %>
<% } %>
</div>
<% } %>

<h2>Upcoming shows</h2>
<% if (shows.isEmpty()) { %>
    <div class="panel empty">No upcoming shows right now.</div>
<% } else { %>
<div class="grid">
<%
    int shownShows = 0;
    for (ShowRow s : shows) {
        if (shownShows++ == 3) break;
%>
<%@ include file="/WEB-INF/jspf/show-card.jspf" %>
<% } %>
</div>
<% } %>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
