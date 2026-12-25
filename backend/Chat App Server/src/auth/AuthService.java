package auth;

import database.Database;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.*;

public class AuthService {
    public boolean registerUser(String username, String password) throws SQLException{
        String password_hash = BCrypt.hashpw(password, BCrypt.gensalt());

        String sql = "INSERT INTO users (username, password_hash) VALUES (?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            stmt.setString(2, password_hash);
            stmt.executeUpdate();
            return true;
        } catch (SQLIntegrityConstraintViolationException e) {
            return false;
        }
    }

    public Integer logInUser(String username, String password) throws SQLException{
        String query = "SELECT id, password_hash FROM users WHERE username = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);) {
            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery();){
                if (rs.next()) {
                    if (BCrypt.checkpw(password, rs.getString("password_hash"))) {
                        return rs.getInt("id");
                    }
                }
            }
        }
        return null;
    }
}
