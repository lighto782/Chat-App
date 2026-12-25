package database;

import java.sql.Connection;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class Database {
    private static final String url;
    private static final String user;
    private static final String password;

    static {
        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream("config.properties")) {
            props.load(fis);
            url = props.getProperty("db.url");
            user = props.getProperty("db.user");
            password = props.getProperty("db.password");
        } catch (IOException e) {
            throw new RuntimeException("Failed to load config.properties", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    void main() {
        try (Connection conn = Database.getConnection()) {
            System.out.println("DB Connected! Valid: " + conn.isValid(2));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

}
