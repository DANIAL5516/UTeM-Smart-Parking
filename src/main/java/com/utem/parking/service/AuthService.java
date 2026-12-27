package com.utem.parking.service;

import java.sql.SQLException;

import com.utem.parking.dao.UserDAO;
import com.utem.parking.model.User;
import com.utem.parking.util.PasswordUtil;

public class AuthService {

    private final UserDAO userDAO;

    public AuthService() {
        this.userDAO = new UserDAO();
    }

    // Login using Student / Staff ID and password
    public User login(String identifier, String password)
            throws SQLException {

        if (identifier == null || identifier.isBlank()
                || password == null || password.isBlank()) {

            return null;
        }

        identifier = identifier.trim();

        User user = userDAO.findByIdentifier(identifier);

        if (user == null) {
            return null;
        }

        // Check account status
        if (!"ACTIVE".equalsIgnoreCase(user.getAccountStatus())) {
            return null;
        }

        // Retrieve stored password hash
        String storedHash = userDAO.findPasswordHash(identifier);

        // Verify password
        if (!PasswordUtil.verifyPassword(password, storedHash)) {
            return null;
        }

        return user;
    }

    // Register a new student account
    public boolean register(
            String identifier,
            String fullName,
            String email,
            String password,
            String confirmPassword) throws SQLException {

        // Validate required fields
        if (isBlank(identifier) || isBlank(fullName)
                || isBlank(email) || isBlank(password)
                || isBlank(confirmPassword)) {

            throw new IllegalArgumentException(
                    "Please complete all required fields.");
        }

        identifier = identifier.trim();
        fullName = fullName.trim();
        final String cleanEmail = email.trim();

        // Validate email format
        if (!cleanEmail.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            throw new IllegalArgumentException(
                    "Please enter a valid email address.");
        }

        // Validate password length
        if (password.length() < 8) {
            throw new IllegalArgumentException(
                    "Password must contain at least 8 characters.");
        }

        // Check password confirmation
        if (!password.equals(confirmPassword)) {
            throw new IllegalArgumentException(
                    "Password confirmation does not match.");
        }

        // Check duplicate identifier and email
        if (userDAO.findByIdentifier(identifier) != null) {
            throw new IllegalArgumentException(
                    "This Student / Staff ID is already registered.");
        }

        if (userDAO.findAll().stream()
                .anyMatch(user -> user.getEmail().equalsIgnoreCase(cleanEmail))) {

            throw new IllegalArgumentException(
                    "This email address is already registered.");
        }

        // Hash password before storing
        String passwordHash = PasswordUtil.hashPassword(password);

        User newUser = new User();
        newUser.setUserIdentifier(identifier);
        newUser.setFullName(fullName);
        newUser.setEmail(cleanEmail);
        newUser.setRole("STUDENT");
        newUser.setAccountStatus("ACTIVE");
        newUser.setDeleted(false);

        return userDAO.createUser(newUser, passwordHash);
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}