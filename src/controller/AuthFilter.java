package controller;

import java.io.IOException;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * Guards every address under /user/ and /admin/ ON THE SERVER.
 * - not logged in            -> sent to the login page
 * - normal user on /admin/*  -> 403 Forbidden
 * - admin on /user/*         -> sent to the admin dashboard
 */
@WebFilter(urlPatterns = {"/user/*", "/admin/*"})
public class AuthFilter implements javax.servlet.Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        // Stops the browser showing a saved copy of a protected page after logout
        resp.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
        resp.setHeader("Pragma", "no-cache");
        resp.setDateHeader("Expires", 0);

        HttpSession session = req.getSession(false);
        String role = (session == null) ? null : (String) session.getAttribute("role");
        boolean adminArea = req.getServletPath().startsWith("/admin");

        if (role == null) {
            resp.sendRedirect(req.getContextPath() + "/login.html");
        } else if (adminArea && !"ADMIN".equals(role)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Admins only.");
        } else if (!adminArea && !"USER".equals(role)) {
            resp.sendRedirect(req.getContextPath() + "/admin/dashboard.jsp");
        } else {
            chain.doFilter(request, response);
        }
    }
}
