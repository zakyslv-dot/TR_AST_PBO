package view;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.User;

public class MainFrame extends JFrame {

    public MainFrame(User user) {
        super("Sistem Kasir");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 650);
        setLocationRelativeTo(null);

        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        header.add(new JLabel("Login sebagai: " + user.getNamaLengkap() + " (" + user.getRole() + ")"),
                BorderLayout.WEST);
        JButton btnLogout = new JButton("Logout");
        header.add(btnLogout, BorderLayout.EAST);

        KasirPanel kasir = new KasirPanel(user);
        ProdukPanel produk = new ProdukPanel(user);
        RiwayatPanel riwayat = new RiwayatPanel();

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Kasir", kasir);
        tabs.addTab("Produk", produk);
        tabs.addTab("Riwayat", riwayat);
        tabs.addChangeListener(e -> {
            Component aktif = tabs.getSelectedComponent();
            if (aktif == kasir) kasir.muatData();
            else if (aktif == produk) produk.muatData();
            else riwayat.muatData();
        });

        btnLogout.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });

        add(header, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        SwingUtilities.invokeLater(kasir::muatData);
    }

    // ---------- Helper bersama untuk semua view ----------

    static void error(Component parent, Exception ex) {
        String pesan = ex instanceof IllegalArgumentException
                ? ex.getMessage()
                : "Terjadi kesalahan database:\n" + ex.getMessage();
        JOptionPane.showMessageDialog(parent, pesan, "Peringatan", JOptionPane.WARNING_MESSAGE);
    }

    static DefaultTableModel tabel(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
    }
}
