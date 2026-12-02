package controller;

import java.sql.SQLException;
import model.User;
import model.UserDAO;

public class LoginController {
    private final UserDAO userDAO = new UserDAO();

    public User login(String username, String password) throws SQLException {
        if (username.trim().isEmpty() || password.isEmpty()) {
            throw new IllegalArgumentException("Username dan password wajib diisi.");
        }
        User user = userDAO.login(username.trim(), password);
        if (user == null) {
            throw new IllegalArgumentException("Username atau password salah.");
        }
        return user;
    }
}

