package dao;

import dto.ShowRow;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * All database work for the shows table.
 * Shows whose date has passed are closed automatically (status EXPIRED):
 * every method below first runs expire(), so no scheduler is needed.
 */
public class ShowDAO {

    private static final String SELECT =
            "SELECT s.show_id, s.museum_id, m.name AS museum_name, m.active AS museum_active, "
          + "s.name, s.description, s.show_date, s.start_time, s.end_time, s.price_adult, "
          + "s.capacity, s.booked, s.status, s.image_url "
          + "FROM shows s JOIN museums m ON m.museum_id = s.museum_id ";

    private void expire(Connection con) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "UPDATE shows SET status = 'EXPIRED' WHERE status = 'ACTIVE' AND show_date < CURDATE()")) {
            ps.executeUpdate();
        }
    }

    private ShowRow map(ResultSet rs) throws SQLException {
        ShowRow s = new ShowRow();
        s.id = rs.getInt("show_id");
        s.museumId = rs.getInt("museum_id");
        s.museumName = rs.getString("museum_name");
        s.museumActive = rs.getInt("museum_active") == 1;
        s.name = rs.getString("name");
        s.description = rs.getString("description");
        s.showDate = rs.getDate("show_date").toLocalDate();
        s.startTime = rs.getTime("start_time").toLocalTime();
        s.endTime = rs.getTime("end_time").toLocalTime();
        s.priceAdult = rs.getBigDecimal("price_adult");
        s.capacity = rs.getInt("capacity");
        s.booked = rs.getInt("booked");
        s.status = rs.getString("status");
        s.imageUrl = rs.getString("image_url");
        return s;
    }

    // Upcoming open shows for visitors (optionally only one museum)
    public List<ShowRow> listBookable(Integer museumId) throws SQLException {
        String sql = SELECT + "WHERE s.status = 'ACTIVE' AND m.active = 1 AND s.show_date >= CURDATE()"
                + (museumId != null ? " AND s.museum_id = ?" : "")
                + " ORDER BY s.show_date, s.start_time";
        List<ShowRow> result = new ArrayList<>();
        try (Connection con = Db.get()) {
            expire(con);
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                if (museumId != null) {
                    ps.setInt(1, museumId);
                }
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        result.add(map(rs));
                    }
                }
            }
        }
        return result;
    }

    // Every show, any status (for the admin)
    public List<ShowRow> listAll() throws SQLException {
        List<ShowRow> result = new ArrayList<>();
        try (Connection con = Db.get()) {
            expire(con);
            try (PreparedStatement ps = con.prepareStatement(SELECT + "ORDER BY s.show_date DESC, s.start_time");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(map(rs));
                }
            }
        }
        return result;
    }

    public ShowRow find(int id) throws SQLException {
        try (Connection con = Db.get()) {
            expire(con);
            try (PreparedStatement ps = con.prepareStatement(SELECT + "WHERE s.show_id = ?")) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? map(rs) : null;
                }
            }
        }
    }

    public void insert(ShowRow s) throws SQLException {
        String sql = "INSERT INTO shows (museum_id, name, description, show_date, start_time, end_time, "
                + "price_adult, capacity, image_url) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = Db.get(); PreparedStatement ps = con.prepareStatement(sql)) {
            fill(ps, s);
            ps.executeUpdate();
        }
    }

    public void update(ShowRow s) throws SQLException {
        String sql = "UPDATE shows SET museum_id=?, name=?, description=?, show_date=?, start_time=?, "
                + "end_time=?, price_adult=?, capacity=?, image_url=? WHERE show_id=?";
        try (Connection con = Db.get(); PreparedStatement ps = con.prepareStatement(sql)) {
            fill(ps, s);
            ps.setInt(10, s.id);
            ps.executeUpdate();
        }
    }

    private void fill(PreparedStatement ps, ShowRow s) throws SQLException {
        ps.setInt(1, s.museumId);
        ps.setString(2, s.name);
        ps.setString(3, s.description);
        ps.setDate(4, Date.valueOf(s.showDate));
        ps.setTime(5, Time.valueOf(s.startTime));
        ps.setTime(6, Time.valueOf(s.endTime));
        ps.setBigDecimal(7, s.priceAdult);
        ps.setInt(8, s.capacity);
        ps.setString(9, (s.imageUrl == null || s.imageUrl.isEmpty()) ? null : s.imageUrl);
    }

    // Admin cancels a show: the show and all its bookings are cancelled together.
    public boolean cancel(int id) throws SQLException {
        try (Connection con = Db.get()) {
            con.setAutoCommit(false);
            try {
                int changed;
                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE shows SET status = 'CANCELLED' WHERE show_id = ? AND status = 'ACTIVE'")) {
                    ps.setInt(1, id);
                    changed = ps.executeUpdate();
                }
                if (changed == 0) {
                    con.rollback();
                    return false;
                }
                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE bookings SET booking_status = 'CANCELLED', payment_status = 'TEST_REFUNDED' "
                      + "WHERE show_id = ? AND booking_status = 'CONFIRMED'")) {
                    ps.setInt(1, id);
                    ps.executeUpdate();
                }
                con.commit();
                return true;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    // status = null counts every show
    public int count(String status) throws SQLException {
        try (Connection con = Db.get()) {
            expire(con);
            String sql = "SELECT COUNT(*) FROM shows" + (status != null ? " WHERE status = ?" : "");
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                if (status != null) {
                    ps.setString(1, status);
                }
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? rs.getInt(1) : 0;
                }
            }
        }
    }
}
