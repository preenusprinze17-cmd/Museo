package controller;

import dao.AuthDAO;
import dto.Account;
import util.Json;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/** Receives the login form, checks it against MySQL and starts the session. */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");
        PrintWriter out = resp.getWriter();

        String email = req.getParameter("email");
        String password = req.getParameter("password");

        if (email == null || email.trim().isEmpty() || password == null || password.isEmpty()) {
            out.print(Json.result(false, "Please enter your email and password."));
            return;
        }

        try {
            Account account = new AuthDAO().login(email, password);

            if (account == null) {
                resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                out.print(Json.result(false, "Invalid email or password."));
                return;
            }

            // New session after login (prevents session fixation)
            HttpSession old = req.getSession(false);
            if (old != null) {
                old.invalidate();
            }
            HttpSession session = req.getSession(true);
            session.setAttribute("userId", account.id);
            session.setAttribute("userName", account.name);
            session.setAttribute("role", account.role);
            session.setMaxInactiveInterval(30 * 60);   // 30 minutes without activity

            String page = "ADMIN".equals(account.role) ? "admin/dashboard.jsp" : "user/dashboard.jsp";
            out.print(Json.result(true, "Login successful!", page));

        } catch (SQLException e) {
            log("Login database error", e);
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print(Json.result(false, "Server error. Please try again."));
        }
    }
}
