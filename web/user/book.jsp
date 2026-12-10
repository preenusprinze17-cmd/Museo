<%@ page errorPage="/error.jsp" %>
<%@ page import="java.util.*, java.math.BigDecimal, dao.*, dto.*, model.Ticket, util.Html, util.Pricing" %>
<% String pageTitle = "Book tickets"; %>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<%
    int showId = 0;
    try { showId = Integer.parseInt(request.getParameter("showId")); } catch (Exception ex) { showId = 0; }
    ShowRow show = new ShowDAO().find(showId);
    if (show == null || !show.bookable()) {
%>
<div class="panel"><h1>This show is not available</h1>
    <p class="muted">It may be sold out, cancelled, or the date has passed.</p>
    <p><a class="btn btn-primary" href="<%= ctx %>/user/shows.jsp">Browse shows</a></p></div>
<% } else { %>
<h1>Book tickets</h1>
<hr class="gold-rule">
<div class="panel">
<% if (show.imageUrl != null && !show.imageUrl.isEmpty()) { %>
    <img class="thumb" src="<%= Html.esc(show.imageUrl) %>" alt="<%= Html.esc(show.name) %>" referrerpolicy="no-referrer"
         onerror="this.style.display='none'">
<% } %>
    <h3><%= Html.esc(show.name) %></h3>
    <p><strong><%= Html.esc(show.museumName) %></strong></p>
    <p><%= Html.esc(show.dateText()) %> &middot; <%= Html.esc(show.timeText()) %></p>
    <p class="muted"><%= Html.esc(show.description) %></p>
    <p><strong><%= show.available() %></strong> of <%= show.capacity %> tickets are available.</p>
</div>

<form method="post" action="<%= ctx %>/user/booking">
    <input type="hidden" name="action" value="review">
    <input type="hidden" name="showId" value="<%= show.id %>">
    <div class="table-wrap">
        <table class="table">
            <thead><tr><th>Ticket category</th><th>Price</th><th>Quantity</th><th>Subtotal</th></tr></thead>
            <tbody>
<% for (Ticket.Category c : Pricing.CATEGORIES) { BigDecimal price = show.price(c); %>
                <tr>
                    <td><label for="q_<%= c.name().toLowerCase() %>" style="margin:0;font-weight:400"><%= Pricing.label(c) %></label></td>
                    <td>Rs. <%= price %></td>
                    <td><input class="qty" type="number" id="q_<%= c.name().toLowerCase() %>" name="<%= c.name().toLowerCase() %>"
                               min="0" max="<%= show.available() %>" value="0" data-price="<%= price %>"></td>
                    <td class="sub">Rs. 0.00</td>
                </tr>
<% } %>
            </tbody>
        </table>
    </div>
    <div class="panel" style="margin-top:24px">
        <div class="total-line" style="margin-top:0;padding-top:0;border-top:0"><span>Tickets selected</span><strong id="count">0</strong></div>
        <div class="total-line"><span>Total amount</span><strong id="total">Rs. 0.00</strong></div>
        <p class="hint">The final price is checked again on the server before your booking is confirmed.</p>
        <div class="actions" style="margin-top:16px">
            <button class="btn btn-primary" type="submit" id="continueBtn" disabled>Continue to payment</button>
            <a class="btn btn-outline" href="<%= ctx %>/user/shows.jsp">Back</a>
        </div>
    </div>
</form>
<script>
(function () {
    var inputs = document.querySelectorAll('.qty');
    var totalEl = document.getElementById('total');
    var countEl = document.getElementById('count');
    var button = document.getElementById('continueBtn');
    var max = <%= show.available() %>;
    function update() {
        var total = 0, count = 0;
        inputs.forEach(function (input) {
            var q = parseInt(input.value, 10);
            if (isNaN(q) || q < 0) { q = 0; }
            var line = q * parseFloat(input.getAttribute('data-price'));
            input.closest('tr').querySelector('.sub').textContent = 'Rs. ' + line.toFixed(2);
            total += line;
            count += q;
        });
        totalEl.textContent = 'Rs. ' + total.toFixed(2);
        countEl.textContent = count;
        button.disabled = (count < 1 || count > max);
    }
    inputs.forEach(function (input) { input.addEventListener('input', update); });
    update();
})();
</script>
<% } %>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
