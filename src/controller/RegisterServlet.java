
package controller;

import dao.UserDAO;
import exception.InvalidInputException;
import model.User;
import util.Json;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");

        String name = request.getParameter("name");
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");

        try {
            if (name == null || email == null || phone == null ||
                password == null || confirmPassword == null) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().write(
                    Json.result(false, "Please fill in all fields.")
                );
                return;
            }

            if (!password.equals(confirmPassword)) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().write(
                    Json.result(false, "Passwords do not match.")
                );
                return;
            }

            User user = new User(name, email, password, phone);
            boolean saved = userDAO.addUser(user);

            if (saved) {
                response.setStatus(HttpServletResponse.SC_CREATED);
                response.getWriter().write(
                    Json.result(true,
                        "Registration successful! You can now log in.")
                );
            } else {
                response.setStatus(HttpServletResponse.SC_CONFLICT);
                response.getWriter().write(
                    Json.result(false, "This email is already registered.")
                );
            }

        } catch (InvalidInputException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write(
                Json.result(false, e.getMessage())
            );
        } catch (SQLException e) {
            getServletContext().log("Registration database error", e);
            response.setStatus(
                HttpServletResponse.SC_INTERNAL_SERVER_ERROR
            );
            response.getWriter().write(
                Json.result(false,
                    "Registration failed. Check the database connection.")
            );
        }
    }
}
