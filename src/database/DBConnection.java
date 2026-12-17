
package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL =
        "jdbc:mysql://127.0.0.1:3306/utem_sporthub_db";

    private static final String USER = "sporthub_app";

    public static Connection getConnection() throws SQLException {

        String password = System.getenv("SPORTHUB_DB_PASSWORD");

        if (password == null) {
            throw new SQLException("Database password is not configured.");
        }

        return DriverManager.getConnection(URL, USER, password);
    }

    public static void main(String[] args) {

        try (Connection conn = getConnection()) {

            System.out.println("================================");
            System.out.println("Database connected successfully!");
            System.out.println("Database: " + conn.getCatalog());
            System.out.println("================================");

        } catch (SQLException e) {

            System.out.println("Database connection failed!");
            System.out.println(e.getMessage());
        }
    }
}

