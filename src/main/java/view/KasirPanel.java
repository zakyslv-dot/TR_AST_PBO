package view;

import controller.KasirController;
import controller.ProdukController;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.*;

public class KasirPanel extends JPanel {
    private final KasirController controller;
    private final ProdukController produkController = new ProdukController();
    private final DefaultTableModel modelProduk = MainFrame.tabel("Kode", "Nama", "Harga", "Stok");
    private final DefaultTableModel modelKeranjang = MainFrame.tabel("Kode", "Nama", "Harga", "Jumlah", "Subtotal");
    private final JTable tblProduk = new JTable(modelProduk);
    private final JTable tblKeranjang = new JTable(modelKeranjang);
    private final JTextField txtCari = new JTextField(15);
    private final JTextField txtKode = new JTextField(10);
    private final JSpinner spnJumlah = new JSpinner(new SpinnerNumberModel(1, 1, 100000, 1));
    private final JTextField txtBayar = new JTextField(12);
    private final JLabel lblTotal = new JLabel("Total: Rp 0");
    private List<Produk> produk = new ArrayList<>();

    public KasirPanel(User user) {
        super(new BorderLayout(10, 10));
        controller = new KasirController(user);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Kiri: daftar produk
        JPanel kiri = new JPanel(new BorderLayout(5, 5));
        kiri.setBorder(BorderFactory.createTitledBorder("Daftar Produk (klik 2x untuk menambah)"));
        JPanel cari = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnCari = new JButton("Cari");
        cari.add(txtCari);
        cari.add(btnCari);
        kiri.add(cari, BorderLayout.NORTH);
        kiri.add(new JScrollPane(tblProduk), BorderLayout.CENTER);

        // Kanan: keranjang
        JPanel kanan = new JPanel(new BorderLayout(5, 5));
        kanan.setBorder(BorderFactory.createTitledBorder("Keranjang"));
        JPanel input = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnTambah = new JButton("Tambah");
        input.add(new JLabel("Kode:"));
        input.add(txtKode);
        input.add(new JLabel("Jumlah:"));
        input.add(spnJumlah);
        input.add(btnTambah);
        kanan.add(input, BorderLayout.NORTH);
        kanan.add(new JScrollPane(tblKeranjang), BorderLayout.CENTER);

        JPanel bawah = new JPanel(new GridLayout(0, 1));
        lblTotal.setFont(lblTotal.getFont().deriveFont(Font.BOLD, 22f));
        bawah.add(lblTotal);
        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnHapus = new JButton("Hapus Item");
        JButton btnBatal = new JButton("Batal");
        JButton btnBayar = new JButton("Bayar");
        aksi.add(new JLabel("Uang bayar:"));
        aksi.add(txtBayar);
        aksi.add(btnBayar);
        aksi.add(btnHapus);
        aksi.add(btnBatal);
        bawah.add(aksi);
        kanan.add(bawah, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, kiri, kanan);
        split.setResizeWeight(0.4);
        split.setDividerLocation(400);
        add(split, BorderLayout.CENTER);

        btnCari.addActionListener(e -> muatData());
        txtCari.addActionListener(e -> muatData());
        btnTambah.addActionListener(e -> tambah());
        txtKode.addActionListener(e -> tambah()); // cocok untuk barcode scanner
        btnBayar.addActionListener(e -> bayar());
        txtBayar.addActionListener(e -> bayar());
        btnHapus.addActionListener(e -> {
            int row = tblKeranjang.getSelectedRow();
            if (row >= 0) {
                controller.hapus(row);
                tampilkanKeranjang();
            }
        });
        btnBatal.addActionListener(e -> {
            controller.kosongkan();
            txtBayar.setText("");
            tampilkanKeranjang();
        });
        tblProduk.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tblProduk.getSelectedRow();
                if (e.getClickCount() == 2 && row >= 0) {
                    txtKode.setText(produk.get(row).getKodeProduk());
                    tambah();
                }
            }
        });
    }

    public void muatData() {
        try {
            produk = produkController.cari(txtCari.getText());
            modelProduk.setRowCount(0);
            for (Produk p : produk) {
                modelProduk.addRow(new Object[]{p.getKodeProduk(), p.getNamaProduk(),
                        ProdukController.rupiah(p.getHarga()), p.getStok()});
            }
        } catch (Exception ex) {
            MainFrame.error(this, ex);
        }
    }

    private void tambah() {
        try {
            spnJumlah.commitEdit();
            controller.tambah(txtKode.getText(), (Integer) spnJumlah.getValue());
            txtKode.setText("");
            spnJumlah.setValue(1);
            tampilkanKeranjang();
            txtKode.requestFocusInWindow();
        } catch (java.text.ParseException ex) {
            MainFrame.error(this, new IllegalArgumentException("Jumlah tidak valid."));
        } catch (Exception ex) {
            MainFrame.error(this, ex);
        }
    }

    private void bayar() {
        try {
            BigDecimal uang = ProdukController.parseUang(txtBayar.getText());
            Transaksi t = controller.bayar(uang);
            JTextArea struk = new JTextArea(controller.buatStruk(t), 18, 40);
            struk.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
            struk.setEditable(false);
            Object[] opsi = {"Cetak", "Tutup"};
            int pilih = JOptionPane.showOptionDialog(this, new JScrollPane(struk), "Transaksi Berhasil",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, opsi, opsi[1]);
            txtBayar.setText("");
            tampilkanKeranjang();
            muatData(); // perbarui stok
            if (pilih == 0) cetak(struk);
        } catch (Exception ex) {
            MainFrame.error(this, ex);
        }
    }

    private void cetak(JTextArea struk) {
        try {
            struk.print();
        } catch (java.awt.print.PrinterException ex) {
            JOptionPane.showMessageDialog(this, "Gagal mencetak: " + ex.getMessage());
        }
    }

    private void tampilkanKeranjang() {
        modelKeranjang.setRowCount(0);
        for (DetailTransaksi d : controller.getKeranjang()) {
            modelKeranjang.addRow(new Object[]{d.getKodeProduk(), d.getNamaProduk(),
                    ProdukController.rupiah(d.getHargaSatuan()), d.getJumlah(),
                    ProdukController.rupiah(d.getSubtotal())});
        }
        lblTotal.setText("Total: " + ProdukController.rupiah(controller.getTotal()));
    }
}
