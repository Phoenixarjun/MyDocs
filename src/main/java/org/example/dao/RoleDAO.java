package org.example.dao;

import org.example.model.Role;

import java.sql.SQLException;
import java.util.List;

public interface RoleDAO {
    List<Role> getAllRoles() throws SQLException;
}