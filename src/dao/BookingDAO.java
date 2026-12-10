package dao;

import dto.BookingRow;
import exception.InvalidInputException;
import util.Pricing;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Bookings and (simulated) payments. */
public class BookingDAO {

    private static final String SELECT =
            "SELECT b.booking_id, b.user_id, u.name AS customer_name, u.email AS customer_email, "
          + "b.show_id, m.name AS museum_name, s.name AS show_name, s.show_date, s.start_time, s.end_time, "
          + "b.adult_qty, b.child_qty, b.senior_qty, b.student_qty, b.total_qty, b.total_amount, "
          + "b.booking_status, b.payment_status, b.payment_method, b.created_at "
          + "FROM bookings b JOIN users u ON u.user_id = b.user_id "
          + "JOIN shows s ON s.show_id = b.show_id JOIN museums m ON m.museum_id = s.museum_id ";

    /**
     * Creates a booking after a SIMULATED payment succeeded.
     * The show row is locked (FOR UPDATE) and availability is checked again here,
     * so two people can never take the same last seats. The price is read from the
     * database, never from the browser.
     */
    public int create(int userId, int showId, int adult, int child, int senior, int student, String method)
            throws SQLException, InvalidInputException {

        int qty = adult + child + senior + student;
        if (qty < 1) {
            throw new InvalidInputException("Please select at least one ticket.");
        }

        try (Connection con = Db.get()) {
            con.setAutoCommit(false);
            try {
                BigDecimal adultPrice;
                String sql = "SELECT s.price_adult, s.capacity, s.booked, s.status, s.show_date, m.active "
                           + "FROM shows s JOIN museums m ON m.museum_id = s.museum_id "
                           + "WHERE s.show_id = ? FOR UPDATE";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, showId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new InvalidInputException("Show not found.");
                        }
                        if (!"ACTIVE".equals(rs.getString("status")) || rs.getInt("active") != 1
                                || rs.getDate("show_date").toLocalDate().isBefore(LocalDate.now())) {
                            throw new InvalidInputException("This show is no longer open for booking.");
                        }
                        int left = rs.getInt("capacity") - rs.getInt("booked");
                        if (left < qty) {
                            throw new InvalidInputException("Not enough tickets left. Only " + left + " available.");
                        }
                        adultPrice = rs.getBigDecimal("price_adult");
                    }
                }

                BigDecimal total = Pricing.total(adultPrice, adult, child, senior, student);

                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE shows SET booked = booked + ? WHERE show_id = ?")) {
                    ps.setInt(1, qty);
                    ps.setInt(2, showId);
                    ps.executeUpdate();
                }

                int bookingId;
                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO bookings (user_id, show_id, adult_qty, child_qty, senior_qty, student_qty, "
                      + "total_qty, total_amount, booking_status, payment_status, payment_method) "
                      + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'CONFIRMED', 'TEST_PAID', ?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, userId);
                    ps.setInt(2, showId);
                    ps.setInt(3, adult);
                    ps.setInt(4, child);
                    ps.setInt(5, senior);
                    ps.setInt(6, student);
                    ps.setInt(7, qty);
                    ps.setBigDecimal(8, total);
                    ps.setString(9, method);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        bookingId = keys.getInt(1);
                    }
                }

                // Record of the simulated payment (is_test = 1)
                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO payments (booking_id, method, amount, status, is_test) "
                      + "VALUES (?, ?, ?, 'TEST_SUCCESS', 1)")) {
                    ps.setInt(1, bookingId);
                    ps.setString(2, method);
                    ps.setBigDecimal(3, total);
                    ps.executeUpdate();
                }

                con.commit();
                return bookingId;

            } catch (SQLException | InvalidInputException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }

    private BookingRow map(ResultSet rs) throws SQLException {
        BookingRow b = new BookingRow();
        b.id = rs.getInt("booking_id");
        b.userId = rs.getInt("user_id");
        b.customerName = rs.getString("customer_name");
        b.customerEmail = rs.getString("customer_email");
        b.showId = rs.getInt("show_id");
        b.museumName = rs.getString("museum_name");
        b.showName = rs.getString("show_name");
        b.showDate = rs.getDate("show_date").toLocalDate();
        b.startTime = rs.getTime("start_time").toLocalTime();
        b.endTime = rs.getTime("end_time").toLocalTime();
        b.adultQty = rs.getInt("adult_qty");
        b.childQty = rs.getInt("child_qty");
        b.seniorQty = rs.getInt("senior_qty");
        b.studentQty = rs.getInt("student_qty");
        b.totalQty = rs.getInt("total_qty");
        b.totalAmount = rs.getBigDecimal("total_amount");
        b.bookingStatus = rs.getString("booking_status");
        b.paymentStatus = rs.getString("payment_status");
        b.paymentMethod = rs.getString("payment_method");
        b.createdAt = String.valueOf(rs.getTimestamp("created_at"));
        return b;
    }

    private List<BookingRow> query(String where, List<Object> params) throws SQLException {
        List<BookingRow> result = new ArrayList<>();
        try (Connection con = Db.get();
             PreparedStatement ps = con.prepareStatement(SELECT + where + " ORDER BY b.booking_id DESC")) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(map(rs));
                }
            }
        }
        return result;
    }

    // A user's own bookings only
    public List<BookingRow> listForUser(int userId) throws SQLException {
        List<Object> p = new ArrayList<>();
        p.add(userId);
        return query("WHERE b.user_id = ?", p);
    }

    // The booking is returned only if it belongs to this user
    public BookingRow findForUser(int bookingId, int userId) throws SQLException {
        List<Object> p = new ArrayList<>();
        p.add(bookingId);
        p.add(userId);
        List<BookingRow> rows = query("WHERE b.booking_id = ? AND b.user_id = ?", p);
        return rows.isEmpty() ? null : rows.get(0);
    }

    // Admin: any booking
    public BookingRow find(int bookingId) throws SQLException {
        List<Object> p = new ArrayList<>();
        p.add(bookingId);
        List<BookingRow> rows = query("WHERE b.booking_id = ?", p);
        return rows.isEmpty() ? null : rows.get(0);
    }

    private static boolean has(String s) {
        return s != null && !s.trim().isEmpty();
    }

    // Admin search. Any filter can be null or empty.
    public List<BookingRow> search(String bookingId, String customer, String museumId, String showId,
                                   String visitDate, String bookingStatus, String paymentStatus)
            throws SQLException {
        List<String> conditions = new ArrayList<>();
        List<Object> params = new ArrayList<>();

        if (has(bookingId)) {
            try {
                params.add(Integer.parseInt(bookingId.trim()));
                conditions.add("b.booking_id = ?");
            } catch (NumberFormatException e) {
                conditions.add("1 = 0");   // not a number, so nothing can match
            }
        }
        if (has(customer)) {
            conditions.add("(u.name LIKE ? OR u.email LIKE ?)");
            params.add("%" + customer.trim() + "%");
            params.add("%" + customer.trim() + "%");
        }
        if (has(museumId)) {
            try {
                params.add(Integer.parseInt(museumId.trim()));
                conditions.add("m.museum_id = ?");
            } catch (NumberFormatException e) {
                conditions.add("1 = 0");
            }
        }
        if (has(showId)) {
            try {
                params.add(Integer.parseInt(showId.trim()));
                conditions.add("b.show_id = ?");
            } catch (NumberFormatException e) {
                conditions.add("1 = 0");
            }
        }
        if (has(visitDate)) {
            try {
                params.add(Date.valueOf(visitDate.trim()));
                conditions.add("s.show_date = ?");
            } catch (IllegalArgumentException e) {
                conditions.add("1 = 0");
            }
        }
        if (has(bookingStatus)) {
            conditions.add("b.booking_status = ?");
            params.add(bookingStatus.trim());
        }
        if (has(paymentStatus)) {
            conditions.add("b.payment_status = ?");
            params.add(paymentStatus.trim());
        }

        String where = conditions.isEmpty() ? "" : "WHERE " + String.join(" AND ", conditions);
        return query(where, params);
    }

    public int countAll() throws SQLException {
        return scalar("SELECT COUNT(*) FROM bookings");
    }

    // Tickets in bookings that are still CONFIRMED
    public int ticketsBooked() throws SQLException {
        return scalar("SELECT COALESCE(SUM(total_qty), 0) FROM bookings WHERE booking_status = 'CONFIRMED'");
    }

    private int scalar(String sql) throws SQLException {
        try (Connection con = Db.get();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
}
