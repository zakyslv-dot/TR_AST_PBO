package model;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProdukDAO {
    private static final String SELECT =
            "SELECT p.*, k.nama_kategori FROM produk p "
          + "LEFT JOIN kategori k ON p.id_kategori = k.id_kategori ";

    public List<Produk> search(String keyword) throws SQLException {
        List<Produk> list = new ArrayList<>();
        String sql = SELECT + "WHERE p.kode_produk LIKE ? OR p.nama_produk LIKE ? ORDER BY p.nama_produk";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public Produk findByKode(String kode) throws SQLException {
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT + "WHERE p.kode_produk = ?")) {
            ps.setString(1, kode);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public void insert(Produk p) throws SQLException {
        String sql = "INSERT INTO produk (id_kategori, kode_produk, nama_produk, harga, stok) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            isi(ps, p);
            ps.executeUpdate();
        }
    }

    public void update(Produk p) throws SQLException {
        String sql = "UPDATE produk SET id_kategori=?, kode_produk=?, nama_produk=?, harga=?, stok=? "
                   + "WHERE id_produk=?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            isi(ps, p);
            ps.setInt(6, p.getIdProduk());
            ps.executeUpdate();
        }
    }

    public void delete(int idProduk) throws SQLException {
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM produk WHERE id_produk = ?")) {
            ps.setInt(1, idProduk);
            ps.executeUpdate();
        }
    }

    private void isi(PreparedStatement ps, Produk p) throws SQLException {
        ps.setInt(1, p.getIdKategori());
        ps.setString(2, p.getKodeProduk());
        ps.setString(3, p.getNamaProduk());
        ps.setBigDecimal(4, p.getHarga());
        ps.setInt(5, p.getStok());
    }

    private Produk map(ResultSet rs) throws SQLException {
        Produk p = new Produk();
        p.setIdProduk(rs.getInt("id_produk"));
        p.setIdKategori(rs.getInt("id_kategori"));
        p.setKodeProduk(rs.getString("kode_produk"));
        p.setNamaProduk(rs.getString("nama_produk"));
        p.setNamaKategori(rs.getString("nama_kategori"));
        p.setHarga(rs.getBigDecimal("harga"));
        p.setStok(rs.getInt("stok"));
        return p;
    }
}

