package model;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.*;

public class UserDAO {

    /** Mengembalikan null jika username/password salah. */
    public User login(String username, String password) throws SQLException {
        String sql = "SELECT id_user, username, nama_lengkap, role FROM users "
                   + "WHERE username = ? AND password = ?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, hash(password));
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                return new User(rs.getInt("id_user"), rs.getString("username"),
                        rs.getString("nama_lengkap"), rs.getString("role"));
            }
        }
    }

    // Sama hasilnya dengan SHA2(password, 256) di MySQL
    private static String hash(String text) {
        try {
            byte[] bytes = MessageDigest.getInstance("SHA-256")
                    .digest(text.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}

