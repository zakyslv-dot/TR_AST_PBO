package view;

import controller.ProdukController;
import controller.RiwayatController;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.*;

public class RiwayatPanel extends JPanel {
    private final RiwayatController controller = new RiwayatController();
    private final DefaultTableModel modelTransaksi =
            MainFrame.tabel("No Faktur", "Tanggal", "Kasir", "Total", "Bayar", "Kembalian");
    private final DefaultTableModel modelDetail =
            MainFrame.tabel("Kode", "Nama", "Harga", "Jumlah", "Subtotal");
    private final JTable tblTransaksi = new JTable(modelTransaksi);
    private final JTextField txtDari = new JTextField(LocalDate.now().withDayOfMonth(1).toString(), 10);
    private final JTextField txtSampai = new JTextField(LocalDate.now().toString(), 10);
    private final JLabel lblRingkasan = new JLabel();
    private List<Transaksi> data = new ArrayList<>();

    public RiwayatPanel() {
        super(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnTampil = new JButton("Tampilkan");
        filter.add(new JLabel("Dari (yyyy-MM-dd):"));
        filter.add(txtDari);
        filter.add(new JLabel("Sampai:"));
        filter.add(txtSampai);
        filter.add(btnTampil);
        add(filter, BorderLayout.NORTH);

        JScrollPane atas = new JScrollPane(tblTransaksi);
        atas.setBorder(BorderFactory.createTitledBorder("Transaksi"));
        JScrollPane bawah = new JScrollPane(new JTable(modelDetail));
        bawah.setBorder(BorderFactory.createTitledBorder("Detail Transaksi"));
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, atas, bawah);
        split.setResizeWeight(0.6);
        add(split, BorderLayout.CENTER);
        add(lblRingkasan, BorderLayout.SOUTH);

        tblTransaksi.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblTransaksi.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) tampilkanDetail();
        });
        btnTampil.addActionListener(e -> muatData());
    }

    public void muatData() {
        try {
            data = controller.cari(txtDari.getText(), txtSampai.getText());
            modelTransaksi.setRowCount(0);
            modelDetail.setRowCount(0);
            BigDecimal omzet = BigDecimal.ZERO;
            DateTimeFormatter format = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
            for (Transaksi t : data) {
                omzet = omzet.add(t.getTotal());
                modelTransaksi.addRow(new Object[]{t.getNoFaktur(), t.getTanggal().format(format),
                        t.getNamaKasir(), ProdukController.rupiah(t.getTotal()),
                        ProdukController.rupiah(t.getBayar()), ProdukController.rupiah(t.getKembalian())});
            }
            lblRingkasan.setText("Jumlah transaksi: " + data.size()
                    + "    Total penjualan: " + ProdukController.rupiah(omzet));
        } catch (Exception ex) {
            MainFrame.error(this, ex);
        }
    }

    private void tampilkanDetail() {
        modelDetail.setRowCount(0);
        int row = tblTransaksi.getSelectedRow();
        if (row < 0) return;
        try {
            for (DetailTransaksi d : controller.detail(data.get(row).getIdTransaksi())) {
                modelDetail.addRow(new Object[]{d.getKodeProduk(), d.getNamaProduk(),
                        ProdukController.rupiah(d.getHargaSatuan()), d.getJumlah(),
                        ProdukController.rupiah(d.getSubtotal())});
            }
        } catch (Exception ex) {
            MainFrame.error(this, ex);
        }
    }
}
