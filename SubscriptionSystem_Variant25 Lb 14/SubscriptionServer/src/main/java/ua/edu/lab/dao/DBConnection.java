package ua.edu.lab.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    // Звичайне підключення збережено. Для тесту параметри задаються через -Dsubscription.db.*
    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/subscription_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";

    public static Connection getConnection() {
        String url = System.getProperty("subscription.db.url", DEFAULT_URL);
        String user = System.getProperty("subscription.db.user", "root");
        String password = System.getProperty("subscription.db.password", "");

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(url, user, password);
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("Не знайдено драйвер MySQL JDBC", e);
        } catch (SQLException e) {
            throw new RuntimeException("Не вдалося підключитися до бази даних", e);
        }
    }
}
