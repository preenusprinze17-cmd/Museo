package controller;

import dao.MuseumDAO;
import dao.ShowDAO;
import dto.MuseumRow;
import dto.ShowRow;
import util.Flash;
import util.Limits;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/** Admin: add, edit and cancel shows (the server checks every field). */
@WebServlet("/admin/show-action")
public class AdminShowServlet extends HttpServlet {

    private final ShowDAO dao = new ShowDAO();

    private static String text(HttpServletRequest req, String name) {
        String v = req.getParameter(name);
        return v == null ? "" : v.trim();
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession();
        String base = req.getContextPath() + "/admin/";
        String action = text(req, "action");

        try {
            int id = 0;
            try {
                id = Integer.parseInt(text(req, "id"));
            } catch (NumberFormatException e) {
                id = 0;
            }
            ShowRow existing = id > 0 ? dao.find(id) : null;

            if ("cancel".equals(action)) {
                if (existing == null || !dao.cancel(id)) {
                    Flash.set(session, "error", "Only an active show can be cancelled.");
                } else {
                    Flash.set(session, "success", "Show cancelled. Its bookings were cancelled (test refund).");
                }
                resp.sendRedirect(base + "shows.jsp");
                return;
            }

            // action = save (add or edit)
            List<String> errors = new ArrayList<>();
            ShowRow s = new ShowRow();
            s.id = id;

            if (id > 0 && existing == null) {
                errors.add("Show not found.");
            } else if (existing != null && !"ACTIVE".equals(existing.status)) {
                errors.add("Only an active show can be edited.");
            }
            boolean locked = existing != null && existing.booked > 0;   // has bookings

            s.name = text(req, "name");
            s.description = text(req, "description");
            s.imageUrl = text(req, "imageUrl");
            if (s.name.length() < 2 || s.name.length() > 100) errors.add("Name must be 2 to 100 characters.");
            if (s.description.length() < 10 || s.description.length() > 2000) errors.add("Description must be 10 to 2000 characters.");
            if (!s.imageUrl.isEmpty() && (s.imageUrl.length() > 500 || !s.imageUrl.matches("^https?://\\S+$")))
                errors.add("Image URL must start with http:// or https://");

            if (locked) {
                // With bookings, museum, date and time cannot change
                s.museumId = existing.museumId;
                s.showDate = existing.showDate;
                s.startTime = existing.startTime;
                s.endTime = existing.endTime;
            } else {
                try {
                    s.museumId = Integer.parseInt(text(req, "museumId"));
                } catch (NumberFormatException e) {
                    s.museumId = 0;
                }
                MuseumRow museum = new MuseumDAO().find(s.museumId);
                if (museum == null || !museum.active) errors.add("Please choose an active museum.");

                try {
                    s.showDate = LocalDate.parse(text(req, "showDate"));
                    if (s.showDate.isBefore(LocalDate.now())) errors.add("The show date cannot be in the past.");
                } catch (Exception e) {
                    errors.add("Please enter a valid show date.");
                }
                try {
                    s.startTime = LocalTime.parse(text(req, "startTime"));
                    s.endTime = LocalTime.parse(text(req, "endTime"));
                    if (!s.endTime.isAfter(s.startTime)) errors.add("End time must be after start time.");
                } catch (Exception e) {
                    errors.add("Please enter valid start and end times.");
                }
            }

            try {
                s.priceAdult = new BigDecimal(text(req, "priceAdult")).setScale(2, RoundingMode.HALF_UP);
                if (s.priceAdult.signum() <= 0 || s.priceAdult.compareTo(new BigDecimal("100000")) > 0)
                    errors.add("Price must be more than 0 and at most 100000.");
            } catch (Exception e) {
                errors.add("Please enter a valid price.");
            }
            try {
                s.capacity = Integer.parseInt(text(req, "capacity"));
                if (s.capacity < Limits.MIN_CAPACITY || s.capacity > Limits.MAX_CAPACITY)
                    errors.add("Capacity must be between " + Limits.MIN_CAPACITY + " and " + Limits.MAX_CAPACITY + " tickets.");
                if (existing != null && s.capacity < existing.booked)
                    errors.add("Capacity cannot be less than the " + existing.booked + " tickets already booked.");
            } catch (NumberFormatException e) {
                errors.add("Please enter a valid capacity.");
            }

            if (!errors.isEmpty()) {
                if (existing != null) {
                    s.booked = existing.booked;
                }
                req.setAttribute("error", String.join(" ", errors));
                req.setAttribute("s", s);
                req.getRequestDispatcher("/admin/show-form.jsp").forward(req, resp);
                return;
            }

            if (id > 0) {
                dao.update(s);
                Flash.set(session, "success", "Show updated.");
            } else {
                dao.insert(s);
                Flash.set(session, "success", "Show added.");
            }
            resp.sendRedirect(base + "shows.jsp");

        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}
