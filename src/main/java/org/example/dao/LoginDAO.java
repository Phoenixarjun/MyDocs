package org.example.dao;

import org.example.model.Login;

import java.sql.SQLException;

public interface LoginDAO {
    String addNewLogin(Login login) throws SQLException;
    String loginUser(Login login) throws SQLException;
}