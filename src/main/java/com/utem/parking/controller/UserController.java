
package com.utem.parking.controller;

import java.sql.SQLException;
import java.util.List;

import com.utem.parking.dao.UserDAO;
import com.utem.parking.model.User;
import com.utem.parking.util.PasswordUtil;

public class UserController {

    private final UserDAO userDAO;

    public UserController() {
        userDAO = new UserDAO();
    }

    private void requireAdmin(User currentUser) {
        if (currentUser == null ||
                !"ADMIN".equalsIgnoreCase(currentUser.getRole())) {
            throw new IllegalArgumentException(
                    "Only administrators can manage users.");
        }
    }

    public List<User> getAllUsers(User currentUser) throws SQLException {
        requireAdmin(currentUser);
        return userDAO.findAll();
    }

    public List<User> searchUsers(
            String keyword, User currentUser) throws SQLException {

        requireAdmin(currentUser);

        if (keyword == null || keyword.trim().isEmpty()) {
            return userDAO.findAll();
        }

        return userDAO.search(keyword.trim());
    }

    public boolean createUser(
            String identifier,
            String fullName,
            String email,
            String password,
            String role,
            User currentUser) throws SQLException {

        requireAdmin(currentUser);

        validateUserDetails(identifier, fullName, email);

        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException(
                    "Password must contain at least 8 characters.");
        }

        if (!isAllowedRole(role)) {
            throw new IllegalArgumentException(
                    "New accounts can only be STUDENT or STAFF.");
        }

        User user = new User();
        user.setUserIdentifier(identifier.trim());
        user.setFullName(fullName.trim());
        user.setEmail(email.trim());
        user.setRole(role.toUpperCase());

        String passwordHash = PasswordUtil.hashPassword(password);

        return userDAO.createUser(user, passwordHash, role.toUpperCase());
    }

    public boolean updateUser(
            User targetUser,
            String fullName,
            String email,
            String role,
            String accountStatus,
            User currentUser) throws SQLException {

        requireAdmin(currentUser);

        if (targetUser == null) {
            throw new IllegalArgumentException("Please select a user.");
        }

        validateUserDetails(
                targetUser.getUserIdentifier(), fullName, email);

        String newRole = role.toUpperCase();
        String newStatus = accountStatus.toUpperCase();

        if (!newRole.equals("STUDENT")
                && !newRole.equals("STAFF")
                && !newRole.equals("ADMIN")) {
            throw new IllegalArgumentException("Invalid user role.");
        }

        if (newRole.equals("ADMIN")
                && !targetUser.getRole().equalsIgnoreCase("ADMIN")) {
            throw new IllegalArgumentException(
                    "You cannot promote a user to ADMIN through this module.");
        }

        if (!newStatus.equals("ACTIVE")
                && !newStatus.equals("INACTIVE")) {
            throw new IllegalArgumentException("Invalid account status.");
        }

        // Prevent an administrator from changing their own role/status.
        if (targetUser.getUserId() == currentUser.getUserId()) {
            if (!newRole.equalsIgnoreCase(currentUser.getRole())
                    || !newStatus.equalsIgnoreCase(
                            currentUser.getAccountStatus())) {
                throw new IllegalArgumentException(
                        "You cannot change your own role or account status.");
            }
        }

        targetUser.setFullName(fullName.trim());
        targetUser.setEmail(email.trim());
        targetUser.setRole(newRole);
        targetUser.setAccountStatus(newStatus);

        return userDAO.update(targetUser);
    }

    public boolean deleteUser(
            int userId, User currentUser) throws SQLException {

        requireAdmin(currentUser);

        if (userId == currentUser.getUserId()) {
            throw new IllegalArgumentException(
                    "You cannot delete your own account.");
        }

        return userDAO.softDelete(userId);
    }

    private void validateUserDetails(
            String identifier, String fullName, String email) {

        if (identifier == null || identifier.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "User ID is required.");
        }

        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Full name is required.");
        }

        if (email == null || email.trim().isEmpty()
                || !email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            throw new IllegalArgumentException(
                    "Please enter a valid email address.");
        }
    }

    private boolean isAllowedRole(String role) {
        return role != null &&
                (role.equalsIgnoreCase("STUDENT")
                || role.equalsIgnoreCase("STAFF"));
    }
}
