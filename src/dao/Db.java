package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Db.java - the ONE place that holds the MySQL connection settings.
 * Change USER and PASSWORD to match your MySQL.
 */
public class Db {

    private static final String URL = "jdbc:mysql://localhost:3306/museo";
    private static final String USER = "root";                 // or "museo_app"
    private static final String PASSWORD = "YOUR_PASSWORD";

    static {
        try {
            // Makes sure the MySQL driver is loaded inside Tomcat
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.out.println("MySQL driver not found. Is the jar in web/WEB-INF/lib (or lib)?");
        }
    }

    public static Connection get() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
