package org.example.service;

import org.example.dao.UserDAO;
import org.example.dao.UserDAOImpl;
import org.example.model.User;
import org.example.model.Role;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class UserServiceImpl implements UserService {
    private final UserDAO userDAO = new UserDAOImpl();

    @Override
    public String addNewUser(User user, List<Long> roleIds, Long adminId) throws SQLException {
        if (adminId != null) {
            User admin = userDAO.retrieveUser(adminId);
            if (admin == null || !admin.isAdmin()) {
                return "Error: Only admins can add new users.";
            }
        }
        if (user == null) {
            return "Error: User cannot be null.";
        }
        String username = user.getUsername();
        if (username == null || username.isEmpty() || username.length() > 20 || !Pattern.matches("^[a-zA-Z\\s]+$", username)) {
            return "Error: Username must contain only letters and spaces, and be 1-20 characters.";
        }
        String firstname = user.getFirstname();
        if (firstname != null && !firstname.isEmpty() && !Pattern.matches("^[a-zA-Z\\s]*$", firstname)) {
            return "Error: Firstname must contain only letters and spaces.";
        }
        String lastname = user.getLastname();
        if (lastname != null && !lastname.isEmpty() && !Pattern.matches("^[a-zA-Z\\s]*$", lastname)) {
            return "Error: Lastname must contain only letters and spaces.";
        }
        if (roleIds == null || roleIds.isEmpty()) {
            return "Error: At least one role ID is required.";
        }
        for (Long roleId : roleIds) {
            if (roleId == null || roleId <= 0) {
                return "Error: Invalid role ID: " + roleId;
            }
        }
        String result = userDAO.addNewUser(user);
        if (result.startsWith("New User")) {
            for (Long roleId : roleIds) {
                String roleResult = userDAO.addUserRole(user.getId(), roleId);
                if (!roleResult.contains("successfully")) {
                    return "Error: Failed to assign role ID " + roleId + ": " + roleResult;
                }
            }
        }
        return result;
    }

    @Override
    public String addUserRole(Long userId, Long roleId, Long adminId) throws SQLException {
        User admin = userDAO.retrieveUser(adminId);
        if (admin == null || !admin.isAdmin()) {
            return "Error: Only admins can assign roles.";
        }
        if (userId == null || userId <= 0) {
            return "Error: Invalid user ID.";
        }
        if (roleId == null || roleId <= 0) {
            return "Error: Invalid role ID.";
        }
        return userDAO.addUserRole(userId, roleId);
    }

    @Override
    public String removeUserRole(Long userId, Long roleId, Long adminId) throws SQLException {
        User admin = userDAO.retrieveUser(adminId);
        if (admin == null || !admin.isAdmin()) {
            return "Error: Only admins can remove roles.";
        }
        if (userId == null || userId <= 0) {
            return "Error: Invalid user ID.";
        }
        if (roleId == null || roleId <= 0) {
            return "Error: Invalid role ID.";
        }
        return userDAO.removeUserRole(userId, roleId);
    }

    @Override
    public User retrieveUser(Long id, Long loggedInUserId) throws SQLException {
        if (id == null || id <= 0 || loggedInUserId == null || loggedInUserId <= 0) {
            throw new SQLException("Error: Invalid user ID or logged-in user ID.");
        }
        User loggedInUser = userDAO.retrieveUser(loggedInUserId);
        if (loggedInUser == null) {
            throw new SQLException("Error: Logged-in user not found.");
        }
        if (!loggedInUser.isAdmin() && !id.equals(loggedInUserId)) {
            throw new SQLException("Error: Non-admin users can only view their own data.");
        }
        User user = userDAO.retrieveUser(id);
        if (user == null) {
            throw new SQLException("Error: User not found.");
        }
        return user;
    }

    @Override
    public String updateUser(User user, List<Long> roleIds, Long loggedInUserId) throws SQLException {
        if (user == null || user.getId() == null || user.getId() <= 0 || loggedInUserId == null || loggedInUserId <= 0) {
            return "Error: Invalid user ID or logged-in user ID.";
        }
        User loggedInUser = userDAO.retrieveUser(loggedInUserId);
        if (loggedInUser == null) {
            return "Error: Logged-in user not found.";
        }
        if (!loggedInUser.isAdmin() && !user.getId().equals(loggedInUserId)) {
            return "Error: Non-admin users can only update their own data.";
        }
        String username = user.getUsername();
        if (username == null || username.isEmpty() || username.length() > 20 || !Pattern.matches("^[a-zA-Z\\s]+$", username)) {
            return "Error: Username must contain only letters and spaces, and be 1-20 characters.";
        }
        String firstname = user.getFirstname();
        if (firstname != null && !firstname.isEmpty() && !Pattern.matches("^[a-zA-Z\\s]*$", firstname)) {
            return "Error: Firstname must contain only letters and spaces.";
        }
        String lastname = user.getLastname();
        if (lastname != null && !lastname.isEmpty() && !Pattern.matches("^[a-zA-Z\\s]*$", lastname)) {
            return "Error: Lastname must contain only letters and spaces.";
        }
        if (roleIds == null || roleIds.isEmpty()) {
            return "Error: At least one role ID is required.";
        }
        for (Long roleId : roleIds) {
            if (roleId == null || roleId <= 0) {
                return "Error: Invalid role ID: " + roleId;
            }
        }
        if (!loggedInUser.isAdmin()) {
            User targetUser = userDAO.retrieveUser(user.getId());
            if (targetUser == null) {
                return "Error: Target user not found.";
            }
            List<Long> currentRoleIds = targetUser.getRoles().stream().map(Role::getId).collect(Collectors.toList());
            if (!currentRoleIds.equals(roleIds)) {
                return "Error: Non-admin users cannot modify roles.";
            }
        }
        return userDAO.updateUser(user, roleIds);
    }

    @Override
    public String deleteUser(Long id, Long loggedInUserId) throws SQLException {
        if (id == null || id <= 0 || loggedInUserId == null || loggedInUserId <= 0) {
            return "Error: Invalid user ID or logged-in user ID.";
        }
        User loggedInUser = userDAO.retrieveUser(loggedInUserId);
        if (loggedInUser == null) {
            return "Error: Logged-in user not found.";
        }
        if (!loggedInUser.isAdmin() && !id.equals(loggedInUserId)) {
            return "Error: Non-admin users can only delete their own data.";
        }
        return userDAO.deleteUser(id);
    }

    @Override
    public List<User> retrieveAllUsers(Long loggedInUserId) throws SQLException {
        if (loggedInUserId == null || loggedInUserId <= 0) {
            throw new SQLException("Error: Invalid logged-in user ID.");
        }
        User loggedInUser = userDAO.retrieveUser(loggedInUserId);
        if (loggedInUser == null) {
            throw new SQLException("Error: Logged-in user not found.");
        }
        if (!loggedInUser.isAdmin()) {
            List<User> ownData = new ArrayList<>();
            ownData.add(loggedInUser);
            return ownData;
        }
        return userDAO.retrieveAllUsers();
    }

    @Override
    public User getUserDetails(Long id, Long loggedInUserId) throws SQLException {
        if (id == null || id <= 0 || loggedInUserId == null || loggedInUserId <= 0) {
            throw new SQLException("Error: Invalid user ID or logged-in user ID.");
        }
        User loggedInUser = userDAO.retrieveUser(loggedInUserId);
        if (loggedInUser == null) {
            throw new SQLException("Error: Logged-in user not found.");
        }
        if (!loggedInUser.isAdmin() && !id.equals(loggedInUserId)) {
            throw new SQLException("Error: Non-admin users can only view their own data.");
        }
        User user = userDAO.getUserDetails(id);
        if (user == null) {
            throw new SQLException("Error: User not found.");
        }
        return user;
    }
}