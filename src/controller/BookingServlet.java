
package controller;

import dao.BookingDAO;
import dao.ShowDAO;
import dto.ShowRow;
import exception.InvalidInputException;
import util.Flash;
import util.Limits;

import java.io.IOException;
import java.sql.SQLException;
import java.util.UUID;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * Booking steps for a logged-in user:
 * action=review : validates tickets and opens payment page
 * action=pay    : validates UPI ID and creates the booking
 *
 * This is a test-payment flow. It does not transfer money.
 * No UPI PIN, card number or password is collected or stored.
 */
@WebServlet("/user/booking")
public class BookingServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        HttpSession session = req.getSession(false);

        if (session == null || session.getAttribute("userId") == null) {
            resp.sendRedirect(req.getContextPath() + "/login.html");
            return;
        }

        String base = req.getContextPath() + "/user/";
        String action = req.getParameter("action");

        try {
            if ("review".equals(action)) {
                review(req, resp, session, base);

            } else if ("pay".equals(action)) {
                pay(req, resp, session, base);

            } else {
                resp.sendRedirect(base + "dashboard.jsp");
            }

        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    private int number(HttpServletRequest req, String name) {
        try {
            int n = Integer.parseInt(req.getParameter(name).trim());
            return (n < 0 || n > Limits.MAX_CAPACITY) ? -1 : n;

        } catch (Exception e) {
            return -1;
        }
    }

    // Validate UPI ID format on the server
    private boolean isValidUpiId(String upiId) {

        if (upiId == null || upiId.length() > 320) {
            return false;
        }

        String regex =
            "^[A-Za-z0-9][A-Za-z0-9._-]{1,255}@[A-Za-z0-9][A-Za-z0-9.-]{1,63}$";

        return upiId.matches(regex);
    }

    private void review(HttpServletRequest req, HttpServletResponse resp,
                        HttpSession session, String base)
            throws SQLException, IOException {

        int showId;

        try {
            showId = Integer.parseInt(req.getParameter("showId").trim());

        } catch (Exception e) {
            showId = 0;
        }

        ShowRow show = new ShowDAO().find(showId);

        if (show == null || !show.bookable()) {
            Flash.set(session, "error",
                    "This show is not available for booking.");

            resp.sendRedirect(base + "shows.jsp");
            return;
        }

        int adult = number(req, "adult");
        int child = number(req, "child");
        int senior = number(req, "senior");
        int student = number(req, "student");

        String back = base + "book.jsp?showId=" + showId;

        if (adult < 0 || child < 0 || senior < 0 || student < 0) {
            Flash.set(session, "error",
                    "Please enter valid ticket numbers.");

            resp.sendRedirect(back);
            return;
        }

        int total = adult + child + senior + student;

        if (total < 1) {
            Flash.set(session, "error",
                    "Please select at least one ticket.");

            resp.sendRedirect(back);
            return;
        }

        if (total > show.available()) {
            Flash.set(session, "error",
                    "Only " + show.available()
                    + " tickets are left for this show.");

            resp.sendRedirect(back);
            return;
        }

        session.setAttribute("pending",
                new int[] {showId, adult, child, senior, student});

        session.setAttribute("payToken",
                UUID.randomUUID().toString());

        resp.sendRedirect(base + "payment.jsp");
    }

    private void pay(HttpServletRequest req, HttpServletResponse resp,
                     HttpSession session, String base)
            throws SQLException, IOException {

        int[] p = (int[]) session.getAttribute("pending");

        String expected = (String) session.getAttribute("payToken");
        String token = req.getParameter("token");

        // Check one-time payment token
        if (p == null || expected == null || !expected.equals(token)) {

            session.removeAttribute("pending");
            session.removeAttribute("payToken");

            Flash.set(session, "error",
                    "This payment page has expired or was already used. Please start again.");

            resp.sendRedirect(base + "shows.jsp");
            return;
        }

        // Accept only UPI
        String method = req.getParameter("method");

        if (!"UPI".equals(method)) {

            session.removeAttribute("payToken");
            session.removeAttribute("pending");

            Flash.set(session, "error",
                    "Only UPI payment is available.");

            resp.sendRedirect(base + "book.jsp?showId=" + p[0]);
            return;
        }

        // Validate UPI ID
        String upiId = req.getParameter("upiId");

        if (upiId != null) {
            upiId = upiId.trim();
        }

        if (!isValidUpiId(upiId)) {

            session.removeAttribute("payToken");
            session.removeAttribute("pending");

            Flash.set(session, "error",
                    "Invalid UPI ID. Please enter a valid UPI ID.");

            resp.sendRedirect(base + "book.jsp?showId=" + p[0]);
            return;
        }

        // Token is used only once
        session.removeAttribute("payToken");

        try {

            int userId = (Integer) session.getAttribute("userId");

            int bookingId = new BookingDAO().create(
                    userId,
                    p[0],
                    p[1],
                    p[2],
                    p[3],
                    p[4],
                    method
            );

            session.removeAttribute("pending");

            Flash.set(session, "success",
                    "Booking confirmed. Your tickets are ready.");

            resp.sendRedirect(
                    base + "booking-details.jsp?id=" + bookingId
            );

        } catch (InvalidInputException e) {

            session.removeAttribute("pending");

            Flash.set(session, "error", e.getMessage());

            resp.sendRedirect(base + "book.jsp?showId=" + p[0]);
        }
    }
}
