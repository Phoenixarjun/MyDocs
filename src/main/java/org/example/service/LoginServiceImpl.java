package org.example.service;

import org.example.dao.LoginDAO;
import org.example.dao.LoginDAOImpl;
import org.example.model.Login;

import java.sql.SQLException;
import java.util.regex.Pattern;

public class LoginServiceImpl implements LoginService {
    private final LoginDAO loginDAO = new LoginDAOImpl();

    @Override
    public String addNewLogin(Login login) throws SQLException {
        if (login == null) {
            return "Error: Login cannot be null.";
        }
        if (!login.getPassword().equals(login.getConfirmpassword())) {
            return "Error: Password and Confirm Password do not match.";
        }
        String username = login.getUsername();
        if (username == null || username.isEmpty() || username.length() > 20 || !Pattern.matches("^[a-zA-Z\\s]+$", username)) {
            return "Error: Username must contain only letters and spaces, and be 1-20 characters.";
        }
        String email = login.getEmail();
        if (email == null || !Pattern.matches("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,6}$", email)) {
            return "Error: Invalid email format.";
        }
        if (login.getPassword() == null || login.getPassword().isEmpty()) {
            return "Error: Password cannot be null or empty.";
        }
        Long userid = login.getUserid();
        if (userid == null || userid <= 0) {
            return "Error: Invalid user ID.";
        }
        return loginDAO.addNewLogin(login);
    }

    @Override
    public String loginUser(Login login) throws SQLException {
        if (login == null || login.getEmail() == null || login.getEmail().isEmpty()) {
            return "Error: Email cannot be null or empty.";
        }
        if (login.getPassword() == null || login.getPassword().isEmpty()) {
            return "Error: Password cannot be null or empty.";
        }
        if (!Pattern.matches("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,6}$", login.getEmail())) {
            return "Error: Invalid email format.";
        }
        return loginDAO.loginUser(login);
    }
}