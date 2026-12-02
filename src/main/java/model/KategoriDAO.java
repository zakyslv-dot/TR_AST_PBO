package model;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class KategoriDAO {

    public List<Kategori> getAll() throws SQLException {
        List<Kategori> list = new ArrayList<>();
        String sql = "SELECT id_kategori, nama_kategori FROM kategori ORDER BY nama_kategori";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(new Kategori(rs.getInt(1), rs.getString(2)));
        }
        return list;
    }

    public void insert(String nama) throws SQLException {
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement("INSERT INTO kategori (nama_kategori) VALUES (?)")) {
            ps.setString(1, nama);
            ps.executeUpdate();
        }
    }
}

