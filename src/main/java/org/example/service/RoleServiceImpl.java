package org.example.service;

import org.example.dao.RoleDAO;
import org.example.dao.RoleDAOImpl;
import org.example.model.Role;

import java.sql.SQLException;
import java.util.List;

public class RoleServiceImpl implements RoleService {
    private final RoleDAO roleDAO = new RoleDAOImpl();

    @Override
    public List<Role> getAllRoles() throws SQLException {
        List<Role> roles = roleDAO.getAllRoles();
        if (roles.isEmpty()) {
            throw new SQLException("Error: No roles found.");
        }
        return roles;
    }
}