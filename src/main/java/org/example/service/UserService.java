package org.example.service;

import org.example.model.User;

import java.sql.SQLException;
import java.util.List;

public interface UserService {
    String addNewUser(User user, List<Long> roleIds, Long adminId) throws SQLException;
    String addUserRole(Long userId, Long roleId, Long adminId) throws SQLException;
    String removeUserRole(Long userId, Long roleId, Long adminId) throws SQLException;
    User retrieveUser(Long id, Long loggedInUserId) throws SQLException;
    String updateUser(User user, List<Long> roleIds, Long loggedInUserId) throws SQLException;
    String deleteUser(Long id, Long loggedInUserId) throws SQLException;
    List<User> retrieveAllUsers(Long loggedInUserId) throws SQLException;
    User getUserDetails(Long id, Long loggedInUserId) throws SQLException;
}