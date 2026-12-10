package dao;

import dto.MuseumRow;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** All database work for the museums table. */
public class MuseumDAO {

    private static final String COLS =
            "museum_id, name, description, location, opening_hours, contact, image_url, active";

    private MuseumRow map(ResultSet rs) throws SQLException {
        MuseumRow m = new MuseumRow();
        m.id = rs.getInt("museum_id");
        m.name = rs.getString("name");
        m.description = rs.getString("description");
        m.location = rs.getString("location");
        m.openingHours = rs.getString("opening_hours");
        m.contact = rs.getString("contact");
        m.imageUrl = rs.getString("image_url");
        m.active = rs.getInt("active") == 1;
        return m;
    }

    public List<MuseumRow> list(boolean activeOnly) throws SQLException {
        String sql = "SELECT " + COLS + " FROM museums"
                + (activeOnly ? " WHERE active = 1" : "") + " ORDER BY name";
        List<MuseumRow> result = new ArrayList<>();
        try (Connection con = Db.get();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(map(rs));
            }
        }
        return result;
    }

    public MuseumRow find(int id) throws SQLException {
        try (Connection con = Db.get();
             PreparedStatement ps = con.prepareStatement("SELECT " + COLS + " FROM museums WHERE museum_id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public void insert(MuseumRow m) throws SQLException {
        String sql = "INSERT INTO museums (name, description, location, opening_hours, contact, image_url) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = Db.get(); PreparedStatement ps = con.prepareStatement(sql)) {
            fill(ps, m);
            ps.executeUpdate();
        }
    }

    public void update(MuseumRow m) throws SQLException {
        String sql = "UPDATE museums SET name=?, description=?, location=?, opening_hours=?, "
                + "contact=?, image_url=? WHERE museum_id=?";
        try (Connection con = Db.get(); PreparedStatement ps = con.prepareStatement(sql)) {
            fill(ps, m);
            ps.setInt(7, m.id);
            ps.executeUpdate();
        }
    }

    private void fill(PreparedStatement ps, MuseumRow m) throws SQLException {
        ps.setString(1, m.name);
        ps.setString(2, m.description);
        ps.setString(3, m.location);
        ps.setString(4, m.openingHours);
        ps.setString(5, (m.contact == null || m.contact.isEmpty()) ? null : m.contact);
        ps.setString(6, (m.imageUrl == null || m.imageUrl.isEmpty()) ? null : m.imageUrl);
    }

    // "Delete" = archive. Bookings keep pointing at the museum, so history is never lost.
    public void setActive(int id, boolean active) throws SQLException {
        try (Connection con = Db.get();
             PreparedStatement ps = con.prepareStatement("UPDATE museums SET active = ? WHERE museum_id = ?")) {
            ps.setInt(1, active ? 1 : 0);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    public int countActive() throws SQLException {
        try (Connection con = Db.get();
             PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM museums WHERE active = 1");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
}
