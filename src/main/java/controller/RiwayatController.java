package controller;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import model.*;

public class RiwayatController {
    private final TransaksiDAO transaksiDAO = new TransaksiDAO();

    public List<Transaksi> cari(String dari, String sampai) throws SQLException {
        LocalDate awal, akhir;
        try {
            awal = LocalDate.parse(dari.trim());
            akhir = LocalDate.parse(sampai.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Format tanggal harus yyyy-MM-dd.");
        }
        if (akhir.isBefore(awal)) throw new IllegalArgumentException("Rentang tanggal terbalik.");
        return transaksiDAO.getByPeriode(awal, akhir);
    }

    public List<DetailTransaksi> detail(int idTransaksi) throws SQLException {
        return transaksiDAO.getDetail(idTransaksi);
    }
}

