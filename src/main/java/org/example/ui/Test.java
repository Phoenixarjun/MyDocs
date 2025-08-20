package org.example.ui;

import org.example.dao.UserDAO;
import org.example.dao.UserDAOImpl;
import org.example.model.User;
import org.example.model.Login;
import org.example.model.Role;
import org.example.service.UserService;
import org.example.service.UserServiceImpl;
import org.example.service.RoleService;
import org.example.service.RoleServiceImpl;
import org.example.service.LoginService;
import org.example.service.LoginServiceImpl;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

public class Test {
    private static Long loggedInUserId = null;
    private static final UserDAO userDAO = new UserDAOImpl();

    public static void main(String[] args) {
        UserService userService = new UserServiceImpl();
        RoleService roleService = new RoleServiceImpl();
        LoginService loginService = new LoginServiceImpl();
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            System.out.println("\n=== User Management System ===");
            if (loggedInUserId == null) {
                System.out.println("1. Login");
                System.out.println("2. Register");
            } else {
                System.out.println("1. Logout");
                System.out.println("2. Add New User");
                System.out.println("3. Add New Login");
                System.out.println("4. Assign Role to User");
                System.out.println("5. Remove Role from User");
                System.out.println("6. Retrieve User by ID");
                System.out.println("7. Update User");
                System.out.println("8. Delete User");
                System.out.println("9. Retrieve All Users");
                System.out.println("10. Get User Details by ID");
                System.out.println("11. List Roles");
            }
            System.out.println((loggedInUserId == null ? "3" : "12") + ". Exit");
            System.out.print("Select an option: ");

            String choice = scanner.nextLine();

            try {
                if (loggedInUserId == null) {
                    switch (choice) {
                        case "1":
                            System.out.print("Enter email: ");
                            String loginEmail = scanner.nextLine();
                            System.out.print("Enter password: ");
                            String loginPassword = scanner.nextLine();

                            Login login = new Login();
                            login.setEmail(loginEmail);
                            login.setPassword(loginPassword);

                            String loginResult = loginService.loginUser(login);
                            System.out.println(loginResult);
                            if (loginResult.contains("successful")) {
                                loggedInUserId = login.getUserid();
                                System.out.println("Logged in as User ID: " + loggedInUserId);
                            }
                            break;

                        case "2":
                            System.out.print("Enter username (max 20 characters, letters only): ");
                            String userName = scanner.nextLine();
                            System.out.print("Enter firstname: ");
                            String firstname = scanner.nextLine();
                            System.out.print("Enter lastname: ");
                            String lastname = scanner.nextLine();
                            System.out.print("Enter email: ");
                            String email = scanner.nextLine();
                            System.out.print("Enter password: ");
                            String password = scanner.nextLine();
                            System.out.print("Enter confirm password: ");
                            String confirmPassword = scanner.nextLine();

                            User newUser = new User();
                            newUser.setUsername(userName);
                            newUser.setFirstname(firstname);
                            newUser.setLastname(lastname);

                            Long defaultRoleId = userDAO.getRoleIdByName("user");
                            List<Long> defaultRoleIds = new ArrayList<>();
                            if (defaultRoleId != null) {
                                defaultRoleIds.add(defaultRoleId);
                            } else {
                                System.out.println("Error: Default 'user' role not found.");
                                break;
                            }

                            String addResult = userService.addNewUser(newUser, defaultRoleIds, null);
                            System.out.println(addResult);
                            if (addResult.contains("successful")) {
                                Login newLogin = new Login();
                                newLogin.setUsername(userName);
                                newLogin.setEmail(email);
                                newLogin.setPassword(password);
                                newLogin.setConfirmpassword(confirmPassword);
                                newLogin.setUserid(newUser.getId());

                                String addLoginResult = loginService.addNewLogin(newLogin);
                                System.out.println(addLoginResult);
                            }
                            break;

                        case "3":
                            running = false;
                            System.out.println("Exiting User Management System. Goodbye!");
                            break;

                        default:
                            System.out.println("Error: Invalid option. Please select 1-3.");
                            break;
                    }
                } else {
                    switch (choice) {
                        case "1":
                            loggedInUserId = null;
                            System.out.println("Logged out successfully.");
                            break;

                        case "2":
                            String addResult = addNewUser(scanner, userService, roleService, loggedInUserId);
                            System.out.println(addResult);
                            break;

                        case "3":
                            String addLoginResult = addNewLogin(scanner, loginService);
                            System.out.println(addLoginResult);
                            break;

                        case "4":
                            String assignResult = addUserRole(scanner, userService, roleService, loggedInUserId);
                            System.out.println(assignResult);
                            break;

                        case "5":
                            String removeResult = removeUserRole(scanner, userService, roleService, loggedInUserId);
                            System.out.println(removeResult);
                            break;

                        case "6":
                            User retrieveUser = retrieveUserById(scanner, userService, loggedInUserId);
                            printUserDetails(retrieveUser);
                            break;

                        case "7":
                            String updateResult = updateUser(scanner, userService, roleService, loggedInUserId);
                            System.out.println(updateResult);
                            break;

                        case "8":
                            String deleteResult = deleteUser(scanner, userService, loggedInUserId);
                            System.out.println(deleteResult);
                            break;

                        case "9":
                            List<User> allUsers = retrieveAllUsers(userService, loggedInUserId);
                            printAllUsers(allUsers);
                            break;

                        case "10":
                            User detailsUser = getUserDetails(scanner, userService, loggedInUserId);
                            printUserDetails(detailsUser);
                            break;

                        case "11":
                            List<Role> roles = roleService.getAllRoles();
                            printRoles(roles);
                            break;

                        case "12":
                            running = false;
                            System.out.println("Exiting User Management System. Goodbye!");
                            break;

                        default:
                            System.out.println("Error: Invalid option. Please select 1-12.");
                            break;
                    }
                }
            } catch (SQLException e) {
                System.out.println("Database Error: " + e.getMessage());
            }
        }

        scanner.close();
    }

    private static String addNewUser(Scanner scanner, UserService userService, RoleService roleService, Long loggedInUserId) throws SQLException {
        System.out.print("Enter username (max 20 characters, letters only): ");
        String userName = scanner.nextLine();
        System.out.print("Enter firstname: ");
        String firstname = scanner.nextLine();
        System.out.print("Enter lastname: ");
        String lastname = scanner.nextLine();
        System.out.println("Available roles:");
        List<Role> roles = roleService.getAllRoles();
        printRoles(roles);
        System.out.print("Enter role IDs (comma-separated, e.g., 1,2): ");
        String roleIdsInput = scanner.nextLine();
        List<Long> roleIds = new ArrayList<>();
        try {
            for (String id : roleIdsInput.split(",")) {
                roleIds.add(Long.parseLong(id.trim()));
            }
            User newUser = new User();
            newUser.setUsername(userName);
            newUser.setFirstname(firstname);
            newUser.setLastname(lastname);

            return userService.addNewUser(newUser, roleIds, loggedInUserId);
        } catch (NumberFormatException e) {
            return "Error: Invalid role ID format.";
        }
    }

    private static String addNewLogin(Scanner scanner, LoginService loginService) throws SQLException {
        System.out.print("Enter username (max 20 characters, letters only): ");
        String loginUsername = scanner.nextLine();
        System.out.print("Enter email: ");
        String email = scanner.nextLine();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();
        System.out.print("Enter confirm password: ");
        String confirmPassword = scanner.nextLine();
        System.out.print("Enter user ID: ");
        String userIdInput = scanner.nextLine();

        try {
            Long userId = Long.parseLong(userIdInput);
            Login newLogin = new Login();
            newLogin.setUsername(loginUsername);
            newLogin.setEmail(email);
            newLogin.setPassword(password);
            newLogin.setConfirmpassword(confirmPassword);
            newLogin.setUserid(userId);

            return loginService.addNewLogin(newLogin);
        } catch (NumberFormatException e) {
            return "Error: Invalid user ID format.";
        }
    }

    private static String addUserRole(Scanner scanner, UserService userService, RoleService roleService, Long loggedInUserId) throws SQLException {
        System.out.print("Enter user ID: ");
        String assignUserIdInput = scanner.nextLine();
        System.out.println("Available roles:");
        List<Role> roles = roleService.getAllRoles();
        printRoles(roles);
        System.out.print("Enter role ID: ");
        String assignRoleIdInput = scanner.nextLine();

        try {
            Long userId = Long.parseLong(assignUserIdInput);
            Long roleId = Long.parseLong(assignRoleIdInput);
            return userService.addUserRole(userId, roleId, loggedInUserId);
        } catch (NumberFormatException e) {
            return "Error: Invalid user ID or role ID format.";
        }
    }

    private static String removeUserRole(Scanner scanner, UserService userService, RoleService roleService, Long loggedInUserId) throws SQLException {
        System.out.print("Enter user ID: ");
        String removeUserIdInput = scanner.nextLine();
        System.out.println("Available roles:");
        List<Role> roles = roleService.getAllRoles();
        printRoles(roles);
        System.out.print("Enter role ID to remove: ");
        String removeRoleIdInput = scanner.nextLine();

        try {
            Long userId = Long.parseLong(removeUserIdInput);
            Long roleId = Long.parseLong(removeRoleIdInput);
            return userService.removeUserRole(userId, roleId, loggedInUserId);
        } catch (NumberFormatException e) {
            return "Error: Invalid user ID or role ID format.";
        }
    }

    private static User retrieveUserById(Scanner scanner, UserService userService, Long loggedInUserId) throws SQLException {
        System.out.print("Enter user ID: ");
        String retrieveUserIdInput = scanner.nextLine();
        try {
            Long userId = Long.parseLong(retrieveUserIdInput);
            return userService.retrieveUser(userId, loggedInUserId);
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid user ID format.");
            return null;
        }
    }

    private static String updateUser(Scanner scanner, UserService userService, RoleService roleService, Long loggedInUserId) throws SQLException {
        System.out.print("Enter user ID to update: ");
        String updateUserIdInput = scanner.nextLine();
        try {
            Long updateUserId = Long.parseLong(updateUserIdInput);
            System.out.print("Enter new username (max 20 characters, letters only): ");
            String newUserName = scanner.nextLine();
            System.out.print("Enter new firstname: ");
            String newFirstname = scanner.nextLine();
            System.out.print("Enter new lastname: ");
            String newLastname = scanner.nextLine();
            System.out.println("Available roles:");
            List<Role> roles = roleService.getAllRoles();
            printRoles(roles);
            System.out.print("Enter new role IDs (comma-separated, e.g., 1,2): ");
            String newRoleIdsInput = scanner.nextLine();
            List<Long> newRoleIds = new ArrayList<>();
            try {
                for (String id : newRoleIdsInput.split(",")) {
                    newRoleIds.add(Long.parseLong(id.trim()));
                }
                User updateUser = new User();
                updateUser.setId(updateUserId);
                updateUser.setUsername(newUserName);
                updateUser.setFirstname(newFirstname);
                updateUser.setLastname(newLastname);

                return userService.updateUser(updateUser, newRoleIds, loggedInUserId);
            } catch (NumberFormatException e) {
                return "Error: Invalid role ID format.";
            }
        } catch (NumberFormatException e) {
            return "Error: Invalid user ID format.";
        }
    }

    private static String deleteUser(Scanner scanner, UserService userService, Long loggedInUserId) throws SQLException {
        System.out.print("Enter user ID to delete: ");
        String deleteUserIdInput = scanner.nextLine();
        try {
            Long deleteUserId = Long.parseLong(deleteUserIdInput);
            return userService.deleteUser(deleteUserId, loggedInUserId);
        } catch (NumberFormatException e) {
            return "Error: Invalid user ID format.";
        }
    }

    private static List<User> retrieveAllUsers(UserService userService, Long loggedInUserId) throws SQLException {
        return userService.retrieveAllUsers(loggedInUserId);
    }

    private static User getUserDetails(Scanner scanner, UserService userService, Long loggedInUserId) throws SQLException {
        System.out.print("Enter user ID for details: ");
        String detailsUserIdInput = scanner.nextLine();
        try {
            Long detailsUserId = Long.parseLong(detailsUserIdInput);
            return userService.getUserDetails(detailsUserId, loggedInUserId);
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid user ID format.");
            return null;
        }
    }

    private static void printUserDetails(User user) {
        if (user != null) {
            System.out.println("User Details: ");
            System.out.println("ID: " + user.getId());
            System.out.println("Username: " + user.getUsername());
            System.out.println("Firstname: " + user.getFirstname());
            System.out.println("Lastname: " + user.getLastname());
            System.out.println("Roles: " + user.getRoles().stream()
                    .map(Role::getRoleName)
                    .collect(Collectors.joining(", ")));
        }
    }

    private static void printAllUsers(List<User> users) {
        if (users.isEmpty()) {
            System.out.println("No users found.");
        } else {
            System.out.println("All Users:");
            for (User user : users) {
                System.out.println("ID: " + user.getId() +
                        ", Username: " + user.getUsername() +
                        ", Firstname: " + user.getFirstname() +
                        ", Lastname: " + user.getLastname() +
                        ", Roles: " + user.getRoles().stream()
                        .map(Role::getRoleName)
                        .collect(Collectors.joining(", ")));
            }
        }
    }

    private static void printRoles(List<Role> roles) {
        if (roles.isEmpty()) {
            System.out.println("No roles found.");
        } else {
            for (Role role : roles) {
                System.out.println("ID: " + role.getId() + ", Role: " + role.getRoleName());
            }
        }
    }
}