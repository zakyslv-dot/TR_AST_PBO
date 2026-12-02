package controller;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import model.*;

public class ProdukController {
    private static final BigDecimal MAKS = new BigDecimal("9999999999.99"); // batas DECIMAL(12,2)
    private final ProdukDAO produkDAO = new ProdukDAO();
    private final KategoriDAO kategoriDAO = new KategoriDAO();

    public List<Produk> cari(String keyword) throws SQLException {
        return produkDAO.search(keyword.trim());
    }

    public List<Kategori> daftarKategori() throws SQLException {
        return kategoriDAO.getAll();
    }

    public void tambahKategori(String nama) throws SQLException {
        nama = nama.trim();
        if (nama.isEmpty() || nama.length() > 50) {
            throw new IllegalArgumentException("Nama kategori harus 1-50 karakter.");
        }
        kategoriDAO.insert(nama);
    }

    /** idProduk = 0 berarti produk baru. */
    public void simpan(int idProduk, Kategori kategori, String kode, String nama,
                       String harga, String stok) throws SQLException {
        kode = kode.trim();
        nama = nama.trim();
        if (kategori == null) throw new IllegalArgumentException("Pilih kategori.");
        if (kode.isEmpty() || kode.length() > 20) throw new IllegalArgumentException("Kode harus 1-20 karakter.");
        if (nama.isEmpty() || nama.length() > 100) throw new IllegalArgumentException("Nama harus 1-100 karakter.");

        Produk p = new Produk();
        p.setIdProduk(idProduk);
        p.setIdKategori(kategori.getIdKategori());
        p.setKodeProduk(kode);
        p.setNamaProduk(nama);
        p.setHarga(parseUang(harga));
        p.setStok(parseBulat(stok, "Stok"));
        try {
            if (idProduk == 0) produkDAO.insert(p);
            else produkDAO.update(p);
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalArgumentException("Kode produk sudah digunakan.");
        }
    }

    public void hapus(int idProduk) throws SQLException {
        try {
            produkDAO.delete(idProduk);
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalArgumentException("Produk sudah pernah terjual, tidak bisa dihapus.");
        }
    }

    // ---------- Helper format angka ----------

    /** Menerima format 15000, 15.000, atau 15.000,50 */
    public static BigDecimal parseUang(String text) {
        String s = text.trim();
        if (!s.matches("(\\d+|\\d{1,3}(\\.\\d{3})+)(,\\d{1,2})?")) {
            throw new IllegalArgumentException("Format nominal tidak valid (contoh: 15000 atau 15.000).");
        }
        BigDecimal nilai = new BigDecimal(s.replace(".", "").replace(',', '.'));
        if (nilai.compareTo(MAKS) > 0) throw new IllegalArgumentException("Nominal terlalu besar.");
        return nilai;
    }

    public static int parseBulat(String text, String label) {
        try {
            int n = Integer.parseInt(text.trim());
            if (n >= 0) return n;
        } catch (NumberFormatException ignored) {
            // ditangani di bawah
        }
        throw new IllegalArgumentException(label + " harus berupa angka bulat (0 atau lebih).");
    }

    public static String rupiah(BigDecimal nilai) {
        NumberFormat f = NumberFormat.getNumberInstance(new Locale("id", "ID"));
        f.setMaximumFractionDigits(2);
        return "Rp " + f.format(nilai);
    }
}

