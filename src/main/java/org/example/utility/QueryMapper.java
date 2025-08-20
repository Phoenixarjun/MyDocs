package org.example.utility;

public class QueryMapper {
    public static final String ADD_NEW_USER = "INSERT INTO user (username, firstname, lastname) VALUES (?, ?, ?)";
    public static final String ADD_USER_ROLE = "INSERT INTO user_role (userid, roleid) VALUES (?, ?)";
    public static final String REMOVE_USER_ROLE = "DELETE FROM user_role WHERE userid = ? AND roleid = ?";
    public static final String GET_USER_BY_ID = "SELECT u.id, u.username, u.firstname, u.lastname, r.id AS role_id, r.roleName " +
            "FROM user u LEFT JOIN user_role ur ON u.id = ur.userid " +
            "LEFT JOIN role r ON ur.roleid = r.id WHERE u.id = ?";
    public static final String UPDATE_USER = "UPDATE user SET username = ?, firstname = ?, lastname = ? WHERE id = ?";
    public static final String DELETE_USER = "DELETE FROM user WHERE id = ?";
    public static final String DELETE_USER_ROLES = "DELETE FROM user_role WHERE userid = ?";
    public static final String GET_ALL_USERS = "SELECT u.id, u.username, u.firstname, u.lastname, r.id AS role_id, r.roleName " +
            "FROM user u LEFT JOIN user_role ur ON u.id = ur.userid " +
            "LEFT JOIN role r ON ur.roleid = r.id";
    public static final String GET_ALL_ROLES = "SELECT id, roleName FROM role";
    public static final String ADD_NEW_LOGIN = "INSERT INTO login (username, email, password, confirmpassword, userid) VALUES (?, ?, ?, ?, ?)";
    public static final String LOGIN_USER = "SELECT id, username, email, password, confirmpassword, userid " +
            "FROM login WHERE email = ? AND password = ?";
    public static final String GET_USER_DETAILS = "SELECT u.id, u.username, u.firstname, u.lastname, r.id AS role_id, r.roleName " +
            "FROM user u LEFT JOIN user_role ur ON u.id = ur.userid " +
            "LEFT JOIN role r ON ur.roleid = r.id WHERE u.id = ?";
    public static final String GET_ROLE_ID_BY_NAME = "SELECT id FROM role WHERE roleName = ?";
}


