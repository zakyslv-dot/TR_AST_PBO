package main;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import view.LoginFrame;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // pakai tampilan bawaan
            }
            new LoginFrame().setVisible(true);
        });
    }
}

