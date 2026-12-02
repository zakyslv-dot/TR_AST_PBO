package sistem_kasir.config;

import java.sql.Connection;
import java.sql.DriverManager;

public class Database {
    public static Connection getConnection() {
        String url = "jdbc:mysql://localhost/db_kasir";
        String user = "root";
        String password = "";
        try {
            return DriverManager.getConnection(url, user, password);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // Hanya untuk tes koneksi, boleh dihapus nanti
    public static void main(String[] args) {
        try (Connection conn = getConnection()) {
            System.out.println(conn != null ? "berhasil" : "gagal");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}