package util;

import dao.AuthDAO;

import java.util.Scanner;

/**
 * Run ONCE to create the first admin account (the password is typed here,
 * it is not written anywhere in the code).
 *   java -cp "web\WEB-INF\classes;lib\*" util.SetupAdmin
 */
public class SetupAdmin {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        try {
            System.out.print("Admin username: ");
            String username = sc.nextLine().trim();
            System.out.print("Admin email (used to log in): ");
            String email = sc.nextLine().trim();
            System.out.print("Admin password (at least 8 characters): ");
            String password = sc.nextLine();

            if (username.isEmpty() || !email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
                    || password.length() < 8) {
                System.out.println("Invalid details. Nothing was saved.");
                return;
            }

            AuthDAO dao = new AuthDAO();
            if (dao.adminExists(email)) {
                System.out.println("An admin with this email already exists.");
                return;
            }
            dao.createAdmin(username, email, password);
            System.out.println("Admin created. You can now log in with that email and password.");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
