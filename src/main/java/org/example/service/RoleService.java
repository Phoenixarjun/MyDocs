package org.example.service;

import org.example.model.Role;

import java.sql.SQLException;
import java.util.List;

public interface RoleService {
    List<Role> getAllRoles() throws SQLException;
}