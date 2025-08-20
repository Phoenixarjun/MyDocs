package org.example.dao;

import org.example.model.User;
import org.example.model.Role;
import org.example.utility.DBConnectionUtil;
import org.example.utility.QueryMapper;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UserDAOImpl implements UserDAO {

    @Override
    public String addNewUser(User user) throws SQLException {
        try (Connection conn = DBConnectionUtil.getDBConnection();
             PreparedStatement ps = conn.prepareStatement(QueryMapper.ADD_NEW_USER, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getFirstname());
            ps.setString(3, user.getLastname());
            int row = ps.executeUpdate();
            if (row > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        user.setId(rs.getLong(1));
                    }
                }
                return "New User created successfully";
            }
            return "Error adding new user";
        }
    }

    @Override
    public String addUserRole(Long userId, Long roleId) throws SQLException {
        try (Connection conn = DBConnectionUtil.getDBConnection();
             PreparedStatement ps = conn.prepareStatement(QueryMapper.ADD_USER_ROLE)) {
            ps.setLong(1, userId);
            ps.setLong(2, roleId);
            int row = ps.executeUpdate();
            return row > 0 ? "Role assigned successfully" : "Error assigning role";
        }
    }

    @Override
    public String removeUserRole(Long userId, Long roleId) throws SQLException {
        try (Connection conn = DBConnectionUtil.getDBConnection();
             PreparedStatement ps = conn.prepareStatement(QueryMapper.REMOVE_USER_ROLE)) {
            ps.setLong(1, userId);
            ps.setLong(2, roleId);
            int row = ps.executeUpdate();
            return row > 0 ? "Role removed successfully" : "Error removing role or role not assigned";
        }
    }

    @Override
    public User retrieveUser(Long id) throws SQLException {
        if (id == null || id <= 0) {
            return null;
        }
        User user = null;
        try (Connection conn = DBConnectionUtil.getDBConnection();
             PreparedStatement ps = conn.prepareStatement(QueryMapper.GET_USER_BY_ID)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    if (user == null) {
                        user = new User();
                        user.setId(rs.getLong("id"));
                        user.setUsername(rs.getString("username"));
                        user.setFirstname(rs.getString("firstname"));
                        user.setLastname(rs.getString("lastname"));
                    }
                    Long roleId = rs.getLong("role_id");
                    if (!rs.wasNull()) {
                        Role role = new Role();
                        role.setId(roleId);
                        role.setRoleName(rs.getString("roleName"));
                        user.getRoles().add(role);
                    }
                }
            }
            return user;
        }
    }

    @Override
    public String updateUser(User user, List<Long> roleIds) throws SQLException {
        try (Connection conn = DBConnectionUtil.getDBConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(QueryMapper.UPDATE_USER)) {
                    ps.setString(1, user.getUsername());
                    ps.setString(2, user.getFirstname());
                    ps.setString(3, user.getLastname());
                    ps.setLong(4, user.getId());
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = conn.prepareStatement(QueryMapper.DELETE_USER_ROLES)) {
                    ps.setLong(1, user.getId());
                    ps.executeUpdate();
                }
                for (Long roleId : roleIds) {
                    try (PreparedStatement ps = conn.prepareStatement(QueryMapper.ADD_USER_ROLE)) {
                        ps.setLong(1, user.getId());
                        ps.setLong(2, roleId);
                        ps.executeUpdate();
                    }
                }
                conn.commit();
                return "User updated successfully";
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    @Override
    public String deleteUser(Long id) throws SQLException {
        try (Connection conn = DBConnectionUtil.getDBConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(QueryMapper.DELETE_USER_ROLES)) {
                    ps.setLong(1, id);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = conn.prepareStatement(QueryMapper.DELETE_USER)) {
                    ps.setLong(1, id);
                    int row = ps.executeUpdate();
                    conn.commit();
                    return row > 0 ? "User deleted successfully" : "Error deleting user";
                }
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    @Override
    public List<User> retrieveAllUsers() throws SQLException {
        List<User> users = new ArrayList<>();
        try (Connection conn = DBConnectionUtil.getDBConnection();
             PreparedStatement ps = conn.prepareStatement(QueryMapper.GET_ALL_USERS);
             ResultSet rs = ps.executeQuery()) {
            User currentUser = null;
            Long lastUserId = null;
            while (rs.next()) {
                Long userId = rs.getLong("id");
                if (currentUser == null || !userId.equals(lastUserId)) {
                    currentUser = new User();
                    currentUser.setId(userId);
                    currentUser.setUsername(rs.getString("username"));
                    currentUser.setFirstname(rs.getString("firstname"));
                    currentUser.setLastname(rs.getString("lastname"));
                    users.add(currentUser);
                    lastUserId = userId;
                }
                Long roleId = rs.getLong("role_id");
                if (!rs.wasNull()) {
                    Role role = new Role();
                    role.setId(roleId);
                    role.setRoleName(rs.getString("roleName"));
                    currentUser.getRoles().add(role);
                }
            }
            return users;
        }
    }

    @Override
    public User getUserDetails(Long id) throws SQLException {
        return retrieveUser(id);
    }

    @Override
    public Long getRoleIdByName(String roleName) throws SQLException {
        try (Connection conn = DBConnectionUtil.getDBConnection();
             PreparedStatement ps = conn.prepareStatement(QueryMapper.GET_ROLE_ID_BY_NAME)) {
            ps.setString(1, roleName);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong("id");
                }
                return null;
            }
        }
    }
}