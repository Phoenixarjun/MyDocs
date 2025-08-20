package org.example.dao;

import org.example.model.Role;
import org.example.utility.DBConnectionUtil;
import org.example.utility.QueryMapper;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RoleDAOImpl implements RoleDAO {
    @Override
    public List<Role> getAllRoles() throws SQLException {
        List<Role> roles = new ArrayList<>();
        try (Connection conn = DBConnectionUtil.getDBConnection();
             PreparedStatement ps = conn.prepareStatement(QueryMapper.GET_ALL_ROLES);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Role role = new Role();
                role.setId(rs.getLong("id"));
                role.setRoleName(rs.getString("roleName"));
                roles.add(role);
            }
            return roles;
        }
    }
}