package org.example.dao;

import org.example.model.User;

import java.sql.SQLException;
import java.util.List;

public interface UserDAO {
    String addNewUser(User user) throws SQLException;
    String addUserRole(Long userId, Long roleId) throws SQLException;
    String removeUserRole(Long userId, Long roleId) throws SQLException;
    User retrieveUser(Long id) throws SQLException;
    String updateUser(User user, List<Long> roleIds) throws SQLException;
    String deleteUser(Long id) throws SQLException;
    List<User> retrieveAllUsers() throws SQLException;
    User getUserDetails(Long id) throws SQLException;
    Long getRoleIdByName(String roleName) throws SQLException;
}