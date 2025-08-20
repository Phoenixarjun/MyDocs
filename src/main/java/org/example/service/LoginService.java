package org.example.service;

import org.example.model.Login;

import java.sql.SQLException;

public interface LoginService {
    String addNewLogin(Login login) throws SQLException;
    String loginUser(Login login) throws SQLException;
}