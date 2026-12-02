package model;

import java.math.BigDecimal;

public class DetailTransaksi {
    private final int idProduk;
    private final String kodeProduk;
    private final String namaProduk;
    private final BigDecimal hargaSatuan;
    private int jumlah;

    public DetailTransaksi(int idProduk, String kodeProduk, String namaProduk,
                           BigDecimal hargaSatuan, int jumlah) {
        this.idProduk = idProduk;
        this.kodeProduk = kodeProduk;
        this.namaProduk = namaProduk;
        this.hargaSatuan = hargaSatuan;
        this.jumlah = jumlah;
    }

    public int getIdProduk() { return idProduk; }
    public String getKodeProduk() { return kodeProduk; }
    public String getNamaProduk() { return namaProduk; }
    public BigDecimal getHargaSatuan() { return hargaSatuan; }
    public int getJumlah() { return jumlah; }
    public void setJumlah(int jumlah) { this.jumlah = jumlah; }
    public BigDecimal getSubtotal() { return hargaSatuan.multiply(BigDecimal.valueOf(jumlah)); }
}

