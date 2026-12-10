
<%@ page errorPage="/error.jsp" %>
<%@ page import="java.util.*, java.math.BigDecimal, dao.*, dto.*, model.Ticket, util.Html, util.Pricing" %>

<% String pageTitle = "Payment"; %>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<%
    int[] pending = (int[]) session.getAttribute("pending");
    String payToken = (String) session.getAttribute("payToken");

    ShowRow show = (pending == null) ? null : new ShowDAO().find(pending[0]);

    if (pending == null || payToken == null || show == null || !show.bookable()) {
%>

<div class="panel">
    <h1>Nothing to pay for</h1>
    <p class="muted">
        This payment page has expired or the show is no longer available.
    </p>
    <p>
        <a class="btn btn-primary" href="<%= ctx %>/user/shows.jsp">
            Browse shows
        </a>
    </p>
</div>

<%
    } else {

        int[] qty = {
            pending[1], pending[2], pending[3], pending[4]
        };

        BigDecimal total = Pricing.total(
            show.priceAdult,
            pending[1],
            pending[2],
            pending[3],
            pending[4]
        );

        int tickets = pending[1] + pending[2] + pending[3] + pending[4];
%>

<h1>Review and pay</h1>
<hr class="gold-rule">

<div class="panel">

    <h3><%= Html.esc(show.name) %></h3>

    <p>
        <strong><%= Html.esc(show.museumName) %></strong>
    </p>

    <p>
        Visit date: <%= Html.esc(show.dateText()) %>
        &middot;
        Time: <%= Html.esc(show.timeText()) %>
    </p>

    <div class="table-wrap" style="margin-top:16px">

        <table class="table">

            <thead>
                <tr>
                    <th>Category</th>
                    <th>Price per ticket</th>
                    <th>Tickets</th>
                    <th>Amount</th>
                </tr>
            </thead>

            <tbody>

<%
        Ticket.Category[] cats = {
            Ticket.Category.ADULT,
            Ticket.Category.CHILD,
            Ticket.Category.SENIOR,
            Ticket.Category.STUDENT,
            Ticket.Category.DIFFERENTLY_ABLED
        };

        for (int i = 0; i < cats.length; i++) {

            if (qty[i] > 0) {

                BigDecimal price = show.price(cats[i]);
%>

                <tr>
                    <td><%= Pricing.label(cats[i]) %></td>
                    <td>Rs. <%= price %></td>
                    <td><%= qty[i] %></td>
                    <td>
                        Rs. <%= price.multiply(BigDecimal.valueOf(qty[i])) %>
                    </td>
                </tr>

<%
            }
        }
%>

            </tbody>

        </table>

    </div>

    <div class="total-line">
        <span>Total (<%= tickets %> ticket(s))</span>
        <strong>Rs. <%= total %></strong>
    </div>

</div>


<!-- UPI PAYMENT SECTION -->

<form method="post"
      action="<%= ctx %>/user/booking"
      class="panel"
      id="paymentForm">

    <input type="hidden" name="action" value="pay">

    <input type="hidden"
           name="token"
           value="<%= Html.esc(payToken) %>">

    <input type="hidden"
           name="method"
           value="UPI">

    <h3>Payment method</h3>

    <div class="radio-row">

        <label>
            <input type="radio" checked disabled>
            UPI
        </label>

    </div>

    <div style="margin-top:20px;">

        <label for="upiId">
            Enter UPI ID
        </label>

        <input
            type="text"
            id="upiId"
            name="upiId"
            placeholder="example@okaxis"
            maxlength="320"
            autocomplete="off"
            required
            style="width:100%; margin-top:8px;"
        >

        <small id="upiError"
               style="display:block; margin-top:8px; color:#c0392b;">
        </small>

        <p class="muted" style="font-size:13px;">
            Enter your UPI ID in the correct format.
            Do not enter your UPI PIN.
        </p>

    </div>

    <div class="actions" style="margin-top:24px;">

        <button
            class="btn btn-primary"
            type="submit"
            name="result"
            value="success">

            Pay Rs. <%= total %>

        </button>

        <a class="btn btn-outline"
           href="<%= ctx %>/user/book.jsp?showId=<%= show.id %>">

            Change tickets

        </a>

    </div>

</form>


<script>

document.getElementById("paymentForm").addEventListener("submit", function(event) {

    const upiInput = document.getElementById("upiId");
    const upiError = document.getElementById("upiError");

    const upiId = upiInput.value.trim();

    // Basic UPI ID format validation
    const upiRegex =
        /^[A-Za-z0-9][A-Za-z0-9._-]{1,255}@[A-Za-z0-9][A-Za-z0-9.-]{1,63}$/;

    upiError.textContent = "";

    if (upiId === "") {

        event.preventDefault();

        upiError.textContent = "Please enter your UPI ID.";

        upiInput.focus();

        return;
    }

    if (!upiRegex.test(upiId)) {

        event.preventDefault();

        upiError.textContent =
            "Invalid UPI ID. Please enter a valid ID, such as name@okaxis.";

        upiInput.focus();

        return;
    }

    // Store the trimmed value
    upiInput.value = upiId;

});

</script>

<%
    }
%>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
