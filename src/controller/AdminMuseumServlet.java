package controller;

import dao.MuseumDAO;
import dto.MuseumRow;
import util.Flash;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/** Admin: add, edit, archive and restore museums (the server checks every field). */
@WebServlet("/admin/museum-action")
public class AdminMuseumServlet extends HttpServlet {

    private final MuseumDAO dao = new MuseumDAO();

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

            if ("archive".equals(action) || "restore".equals(action)) {
                if (dao.find(id) == null) {
                    Flash.set(session, "error", "Museum not found.");
                } else {
                    dao.setActive(id, "restore".equals(action));
                    Flash.set(session, "success", "restore".equals(action)
                            ? "Museum restored." : "Museum archived. Booking history is kept.");
                }
                resp.sendRedirect(base + "museums.jsp");
                return;
            }

            // action = save (add or edit)
            MuseumRow m = new MuseumRow();
            m.id = id;
            m.name = text(req, "name");
            m.description = text(req, "description");
            m.location = text(req, "location");
            m.openingHours = text(req, "openingHours");
            m.contact = text(req, "contact");
            m.imageUrl = text(req, "imageUrl");

            List<String> errors = new ArrayList<>();
            if (m.name.length() < 2 || m.name.length() > 100) errors.add("Name must be 2 to 100 characters.");
            if (m.description.length() < 10 || m.description.length() > 2000) errors.add("Description must be 10 to 2000 characters.");
            if (m.location.length() < 3 || m.location.length() > 200) errors.add("Location must be 3 to 200 characters.");
            if (m.openingHours.length() < 3 || m.openingHours.length() > 100) errors.add("Opening hours must be 3 to 100 characters.");
            if (m.contact.length() > 100) errors.add("Contact must be at most 100 characters.");
            if (!m.imageUrl.isEmpty() && (m.imageUrl.length() > 500 || !m.imageUrl.matches("^https?://\\S+$")))
                errors.add("Image URL must start with http:// or https://");
            if (id > 0 && dao.find(id) == null) errors.add("Museum not found.");

            if (!errors.isEmpty()) {
                req.setAttribute("error", String.join(" ", errors));
                req.setAttribute("m", m);
                req.getRequestDispatcher("/admin/museum-form.jsp").forward(req, resp);
                return;
            }

            if (id > 0) {
                dao.update(m);
                Flash.set(session, "success", "Museum updated.");
            } else {
                dao.insert(m);
                Flash.set(session, "success", "Museum added.");
            }
            resp.sendRedirect(base + "museums.jsp");

        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}
