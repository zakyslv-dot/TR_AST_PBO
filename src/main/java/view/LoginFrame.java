package view;

import controller.LoginController;
import java.awt.*;
import javax.swing.*;
import model.User;

public class LoginFrame extends JFrame {
    private final LoginController controller = new LoginController();
    private final JTextField txtUsername = new JTextField(18);
    private final JPasswordField txtPassword = new JPasswordField(18);

    public LoginFrame() {
        super("Login - Sistem Kasir");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 5, 5, 5);
        g.fill = GridBagConstraints.HORIZONTAL;

        JLabel judul = new JLabel("SISTEM KASIR", SwingConstants.CENTER);
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 20f));
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2;
        form.add(judul, g);

        g.gridwidth = 1; g.gridy = 1;
        form.add(new JLabel("Username"), g);
        g.gridx = 1;
        form.add(txtUsername, g);

        g.gridx = 0; g.gridy = 2;
        form.add(new JLabel("Password"), g);
        g.gridx = 1;
        form.add(txtPassword, g);

        JButton btnLogin = new JButton("Login");
        g.gridx = 0; g.gridy = 3; g.gridwidth = 2;
        form.add(btnLogin, g);

        btnLogin.addActionListener(e -> login());
        getRootPane().setDefaultButton(btnLogin); // tombol Enter = Login

        setContentPane(form);
        pack();
        setLocationRelativeTo(null);
    }

    private void login() {
        try {
            User user = controller.login(txtUsername.getText(), new String(txtPassword.getPassword()));
            new MainFrame(user).setVisible(true);
            dispose();
        } catch (Exception ex) {
            MainFrame.error(this, ex);
        }
    }
}
