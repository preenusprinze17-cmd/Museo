
package controller;

import java.io.IOException;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/** Ends the session and returns to the login page. */
@WebServlet("/logout")
public class LogoutServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        // Prevent browser from caching protected pages
        resp.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        resp.setHeader("Pragma", "no-cache");
        resp.setDateHeader("Expires", 0);

        // Get existing session without creating a new one
        HttpSession session = req.getSession(false);

        // Destroy the session
        if (session != null) {
            session.invalidate();
        }

        // Redirect to login page
        resp.sendRedirect(req.getContextPath() + "/login.html");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED,
                "Please use POST to logout.");
    }
}
