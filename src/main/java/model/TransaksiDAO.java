package model;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TransaksiDAO {

    /** Menyimpan transaksi, detail, dan mengurangi stok dalam satu DB transaction. */
    public void simpan(Transaksi t) throws SQLException {
        try (Connection c = Koneksi.getConnection()) {
            c.setAutoCommit(false);
            try {
                simpanHeader(c, t);
                String sqlDetail = "INSERT INTO detail_transaksi "
                        + "(id_transaksi, id_produk, jumlah, harga_satuan, subtotal) VALUES (?, ?, ?, ?, ?)";
                String sqlStok = "UPDATE produk SET stok = stok - ? WHERE id_produk = ? AND stok >= ?";
                try (PreparedStatement psDetail = c.prepareStatement(sqlDetail);
                     PreparedStatement psStok = c.prepareStatement(sqlStok)) {
                    for (DetailTransaksi d : t.getDetail()) {
                        psStok.setInt(1, d.getJumlah());
                        psStok.setInt(2, d.getIdProduk());
                        psStok.setInt(3, d.getJumlah());
                        if (psStok.executeUpdate() == 0) {
                            throw new SQLException("Stok tidak mencukupi: " + d.getNamaProduk());
                        }
                        psDetail.setInt(1, t.getIdTransaksi());
                        psDetail.setInt(2, d.getIdProduk());
                        psDetail.setInt(3, d.getJumlah());
                        psDetail.setBigDecimal(4, d.getHargaSatuan());
                        psDetail.setBigDecimal(5, d.getSubtotal());
                        psDetail.executeUpdate();
                    }
                }
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    private void simpanHeader(Connection c, Transaksi t) throws SQLException {
        String sql = "INSERT INTO transaksi (id_user, no_faktur, tanggal, total, bayar, kembalian) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, t.getIdUser());
            ps.setString(2, t.getNoFaktur());
            ps.setTimestamp(3, Timestamp.valueOf(t.getTanggal()));
            ps.setBigDecimal(4, t.getTotal());
            ps.setBigDecimal(5, t.getBayar());
            ps.setBigDecimal(6, t.getKembalian());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (!rs.next()) throw new SQLException("Gagal mendapatkan ID transaksi");
                t.setIdTransaksi(rs.getInt(1));
            }
        }
    }

    public List<Transaksi> getByPeriode(LocalDate dari, LocalDate sampai) throws SQLException {
        List<Transaksi> list = new ArrayList<>();
        String sql = "SELECT t.*, u.nama_lengkap FROM transaksi t "
                   + "LEFT JOIN users u ON t.id_user = u.id_user "
                   + "WHERE t.tanggal >= ? AND t.tanggal < ? ORDER BY t.tanggal DESC";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(dari.atStartOfDay()));
            ps.setTimestamp(2, Timestamp.valueOf(sampai.plusDays(1).atStartOfDay()));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Transaksi t = new Transaksi();
                    t.setIdTransaksi(rs.getInt("id_transaksi"));
                    t.setIdUser(rs.getInt("id_user"));
                    t.setNamaKasir(rs.getString("nama_lengkap"));
                    t.setNoFaktur(rs.getString("no_faktur"));
                    t.setTanggal(rs.getTimestamp("tanggal").toLocalDateTime());
                    t.setTotal(rs.getBigDecimal("total"));
                    t.setBayar(rs.getBigDecimal("bayar"));
                    t.setKembalian(rs.getBigDecimal("kembalian"));
                    list.add(t);
                }
            }
        }
        return list;
    }

    public List<DetailTransaksi> getDetail(int idTransaksi) throws SQLException {
        List<DetailTransaksi> list = new ArrayList<>();
        String sql = "SELECT d.*, p.kode_produk, p.nama_produk FROM detail_transaksi d "
                   + "JOIN produk p ON d.id_produk = p.id_produk WHERE d.id_transaksi = ?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idTransaksi);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new DetailTransaksi(rs.getInt("id_produk"), rs.getString("kode_produk"),
                            rs.getString("nama_produk"), rs.getBigDecimal("harga_satuan"),
                            rs.getInt("jumlah")));
                }
            }
        }
        return list;
    }
}

