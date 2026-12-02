package view;

import controller.ProdukController;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.*;

public class ProdukPanel extends JPanel {
    private final ProdukController controller = new ProdukController();
    private final DefaultTableModel model = MainFrame.tabel("Kode", "Nama Produk", "Kategori", "Harga", "Stok");
    private final JTable table = new JTable(model);
    private final JTextField txtCari = new JTextField(20);
    private final JTextField txtKode = new JTextField(15);
    private final JTextField txtNama = new JTextField(15);
    private final JTextField txtHarga = new JTextField(15);
    private final JTextField txtStok = new JTextField(15);
    private final JComboBox<Kategori> cbKategori = new JComboBox<>();
    private List<Produk> data = new ArrayList<>();
    private int idTerpilih = 0;

    public ProdukPanel(User user) {
        super(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnCari = new JButton("Cari");
        atas.add(new JLabel("Cari kode/nama:"));
        atas.add(txtCari);
        atas.add(btnCari);
        add(atas, BorderLayout.NORTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);

        btnCari.addActionListener(e -> tampilkan());
        txtCari.addActionListener(e -> tampilkan());

        if (!user.isAdmin()) return; // kasir hanya boleh melihat produk

        JPanel form = new JPanel(new GridLayout(0, 1, 3, 3));
        form.setBorder(BorderFactory.createTitledBorder("Data Produk"));
        form.add(new JLabel("Kode")); form.add(txtKode);
        form.add(new JLabel("Nama")); form.add(txtNama);
        form.add(new JLabel("Kategori")); form.add(cbKategori);
        form.add(new JLabel("Harga")); form.add(txtHarga);
        form.add(new JLabel("Stok")); form.add(txtStok);

        JButton btnSimpan = new JButton("Simpan");
        JButton btnHapus = new JButton("Hapus");
        JButton btnBaru = new JButton("Baru / Reset");
        JButton btnKategori = new JButton("Tambah Kategori");
        form.add(btnSimpan);
        form.add(btnHapus);
        form.add(btnBaru);
        form.add(btnKategori);

        JPanel kanan = new JPanel(new BorderLayout());
        kanan.add(form, BorderLayout.NORTH);
        add(new JScrollPane(kanan), BorderLayout.EAST);

        table.getSelectionModel().addListSelectionListener(e -> pilih());
        btnSimpan.addActionListener(e -> simpan());
        btnHapus.addActionListener(e -> hapus());
        btnBaru.addActionListener(e -> reset());
        btnKategori.addActionListener(e -> tambahKategori());
    }

    public void muatData() {
        try {
            muatKategori();
            tampilkan();
        } catch (Exception ex) {
            MainFrame.error(this, ex);
        }
    }

    private void muatKategori() throws java.sql.SQLException {
        cbKategori.removeAllItems();
        for (Kategori k : controller.daftarKategori()) cbKategori.addItem(k);
    }

    private void tampilkan() {
        try {
            data = controller.cari(txtCari.getText());
            reset();
            model.setRowCount(0);
            for (Produk p : data) {
                model.addRow(new Object[]{p.getKodeProduk(), p.getNamaProduk(), p.getNamaKategori(),
                        ProdukController.rupiah(p.getHarga()), p.getStok()});
            }
        } catch (Exception ex) {
            MainFrame.error(this, ex);
        }
    }

    private void pilih() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        Produk p = data.get(row);
        idTerpilih = p.getIdProduk();
        txtKode.setText(p.getKodeProduk());
        txtNama.setText(p.getNamaProduk());
        txtHarga.setText(p.getHarga().stripTrailingZeros().toPlainString().replace('.', ','));
        txtStok.setText(String.valueOf(p.getStok()));
        cbKategori.setSelectedIndex(-1);
        for (int i = 0; i < cbKategori.getItemCount(); i++) {
            if (cbKategori.getItemAt(i).getIdKategori() == p.getIdKategori()) cbKategori.setSelectedIndex(i);
        }
    }

    private void simpan() {
        try {
            controller.simpan(idTerpilih, (Kategori) cbKategori.getSelectedItem(), txtKode.getText(),
                    txtNama.getText(), txtHarga.getText(), txtStok.getText());
            JOptionPane.showMessageDialog(this, "Produk berhasil disimpan.");
            tampilkan();
        } catch (Exception ex) {
            MainFrame.error(this, ex);
        }
    }

    private void hapus() {
        if (idTerpilih == 0) {
            MainFrame.error(this, new IllegalArgumentException("Pilih produk yang akan dihapus."));
            return;
        }
        int jawab = JOptionPane.showConfirmDialog(this, "Hapus produk " + txtNama.getText() + "?",
                "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (jawab != JOptionPane.YES_OPTION) return;
        try {
            controller.hapus(idTerpilih);
            tampilkan();
        } catch (Exception ex) {
            MainFrame.error(this, ex);
        }
    }

    private void tambahKategori() {
        String nama = JOptionPane.showInputDialog(this, "Nama kategori baru:");
        if (nama == null) return;
        try {
            controller.tambahKategori(nama);
            muatKategori();
        } catch (Exception ex) {
            MainFrame.error(this, ex);
        }
    }

    private void reset() {
        idTerpilih = 0;
        table.clearSelection();
        txtKode.setText("");
        txtNama.setText("");
        txtHarga.setText("");
        txtStok.setText("");
    }
}
