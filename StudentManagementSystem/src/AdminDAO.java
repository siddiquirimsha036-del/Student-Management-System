import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AdminDAO {

    public static final String DEFAULT_USERNAME = "Rimsha";
    public static final String DEFAULT_PASSWORD = "Rimsha@123";
    private static final String DEFAULT_FULL_NAME = "System Administrator";

    public void createDefaultAdminIfMissing() throws SQLException {
        String countSql = "SELECT COUNT(*) FROM admin";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement countStmt = conn.prepareStatement(countSql);
             ResultSet rs = countStmt.executeQuery()) {
            if (rs.next() && rs.getInt(1) > 0) {
                return;
            }
        }

        String salt = PasswordUtil.generateSalt();
        String hash = PasswordUtil.hashPassword(DEFAULT_PASSWORD.toCharArray(), salt);
        String insertSql = "INSERT INTO admin (username, password_hash, salt, full_name) VALUES (?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(insertSql)) {
            stmt.setString(1, DEFAULT_USERNAME);
            stmt.setString(2, hash);
            stmt.setString(3, salt);
            stmt.setString(4, DEFAULT_FULL_NAME);
            stmt.executeUpdate();
        }
    }

    public boolean authenticate(String username, char[] password) throws SQLException {
        String sql = "SELECT password_hash, salt FROM admin WHERE username = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String salt = rs.getString("salt");
                    String storedHash = rs.getString("password_hash");
                    if (salt == null || storedHash == null) {
                        return false; // incomplete admin row (e.g. created by hand without a salt)
                    }
                    try {
                        return PasswordUtil.verifyPassword(password, salt, storedHash);
                    } catch (IllegalArgumentException badBase64) {
                        return false; // salt was not stored in the expected Base64 format
                    }
                }
            }
        }
        return false;
    }
}