package controller;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import model.*;

public class KasirController {
    private final ProdukDAO produkDAO = new ProdukDAO();
    private final TransaksiDAO transaksiDAO = new TransaksiDAO();
    private final List<DetailTransaksi> keranjang = new ArrayList<>();
    private final User kasir;

    public KasirController(User kasir) {
        this.kasir = kasir;
    }

    public List<DetailTransaksi> getKeranjang() {
        return Collections.unmodifiableList(keranjang);
    }

    public void tambah(String kode, int jumlah) throws SQLException {
        if (jumlah <= 0) throw new IllegalArgumentException("Jumlah harus lebih dari 0.");
        Produk p = produkDAO.findByKode(kode.trim());
        if (p == null) throw new IllegalArgumentException("Produk tidak ditemukan.");

        DetailTransaksi ada = null;
        for (DetailTransaksi d : keranjang) {
            if (d.getIdProduk() == p.getIdProduk()) ada = d;
        }
        long totalJumlah = (long) jumlah + (ada == null ? 0 : ada.getJumlah());
        if (totalJumlah > p.getStok()) {
            throw new IllegalArgumentException("Stok tidak cukup. Tersedia: " + p.getStok());
        }
        if (ada == null) {
            keranjang.add(new DetailTransaksi(p.getIdProduk(), p.getKodeProduk(),
                    p.getNamaProduk(), p.getHarga(), jumlah));
        } else {
            ada.setJumlah((int) totalJumlah);
        }
    }

    public void hapus(int index) {
        keranjang.remove(index);
    }

    public void kosongkan() {
        keranjang.clear();
    }

    public BigDecimal getTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (DetailTransaksi d : keranjang) total = total.add(d.getSubtotal());
        return total;
    }

    public Transaksi bayar(BigDecimal uang) throws SQLException {
        if (keranjang.isEmpty()) throw new IllegalArgumentException("Keranjang masih kosong.");
        BigDecimal total = getTotal();
        if (uang.compareTo(total) < 0) throw new IllegalArgumentException("Uang bayar kurang.");

        LocalDateTime sekarang = LocalDateTime.now();
        Transaksi t = new Transaksi();
        t.setIdUser(kasir.getIdUser());
        t.setNamaKasir(kasir.getNamaLengkap());
        t.setNoFaktur("INV" + sekarang.format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS")));
        t.setTanggal(sekarang);
        t.setTotal(total);
        t.setBayar(uang);
        t.setKembalian(uang.subtract(total));
        t.getDetail().addAll(keranjang);

        transaksiDAO.simpan(t);
        keranjang.clear(); // hanya dikosongkan jika penyimpanan berhasil
        return t;
    }

    public String buatStruk(Transaksi t) {
        StringBuilder sb = new StringBuilder();
        sb.append("========== STRUK BELANJA ==========\n");
        sb.append("No      : ").append(t.getNoFaktur()).append('\n');
        sb.append("Tanggal : ")
          .append(t.getTanggal().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm"))).append('\n');
        sb.append("Kasir   : ").append(t.getNamaKasir()).append('\n');
        sb.append("-----------------------------------\n");
        for (DetailTransaksi d : t.getDetail()) {
            sb.append(d.getNamaProduk()).append('\n');
            sb.append("  ").append(d.getJumlah()).append(" x ")
              .append(ProdukController.rupiah(d.getHargaSatuan())).append(" = ")
              .append(ProdukController.rupiah(d.getSubtotal())).append('\n');
        }
        sb.append("-----------------------------------\n");
        sb.append("Total     : ").append(ProdukController.rupiah(t.getTotal())).append('\n');
        sb.append("Bayar     : ").append(ProdukController.rupiah(t.getBayar())).append('\n');
        sb.append("Kembalian : ").append(ProdukController.rupiah(t.getKembalian())).append('\n');
        sb.append("========== TERIMA KASIH ===========\n");
        return sb.toString();
    }
}

