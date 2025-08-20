package org.example.dao;

import org.example.model.Login;
import org.example.utility.DBConnectionUtil;
import org.example.utility.QueryMapper;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class LoginDAOImpl implements LoginDAO {
    @Override
    public String addNewLogin(Login login) throws SQLException {
        try (Connection conn = DBConnectionUtil.getDBConnection();
             PreparedStatement ps = conn.prepareStatement(QueryMapper.ADD_NEW_LOGIN, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, login.getUsername());
            ps.setString(2, login.getEmail());
            ps.setString(3, login.getPassword());
            ps.setString(4, login.getConfirmpassword());
            ps.setLong(5, login.getUserid());
            int row = ps.executeUpdate();
            if (row > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        login.setId(rs.getLong(1));
                    }
                }
                return "New Login created successfully";
            }
            return "Error adding new login";
        }
    }

    @Override
    public String loginUser(Login login) throws SQLException {
        try (Connection conn = DBConnectionUtil.getDBConnection();
             PreparedStatement ps = conn.prepareStatement(QueryMapper.LOGIN_USER)) {
            ps.setString(1, login.getEmail());
            ps.setString(2, login.getPassword());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    login.setId(rs.getLong("id"));
                    login.setUsername(rs.getString("username"));
                    login.setEmail(rs.getString("email"));
                    login.setPassword(rs.getString("password"));
                    login.setConfirmpassword(rs.getString("confirmpassword"));
                    login.setUserid(rs.getLong("userid"));
                    return "Login successful";
                }
            }
            return "Error: Invalid email or password";
        }
    }
}