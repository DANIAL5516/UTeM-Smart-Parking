
package com.utem.parking.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import com.utem.parking.controller.ActivityLogController;
import com.utem.parking.model.User;
import com.utem.parking.service.AuthService;

public class LoginFrame extends JFrame {

    private JTextField identifierField;
    private JPasswordField passwordField;

    private final AuthService authService;
    private final ActivityLogController activityLogController;

    public LoginFrame() {

        authService = new AuthService();
        activityLogController = new ActivityLogController();

        setTitle("UTeM Smart Parking - Login");
        setSize(1000, 650);
        setMinimumSize(new Dimension(850, 550));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Main background
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(245, 247, 250));

        // Left branding panel
        JPanel brandingPanel = new JPanel(new GridBagLayout());
        brandingPanel.setBackground(new Color(20, 45, 85));

        GridBagConstraints brandGbc = new GridBagConstraints();
        brandGbc.gridx = 0;
        brandGbc.insets = new Insets(12, 30, 12, 30);

        JLabel brandTitle = new JLabel("UTeM");
        brandTitle.setForeground(Color.WHITE);
        brandTitle.setFont(new Font("SansSerif", Font.BOLD, 48));

        JLabel brandSubtitle = new JLabel("SMART PARKING");
        brandSubtitle.setForeground(new Color(210, 220, 235));
        brandSubtitle.setFont(new Font("SansSerif", Font.BOLD, 19));

        JLabel brandDescription = new JLabel(
                "<html><center>Intelligent Parking<br>"
                + "Management System</center></html>");

        brandDescription.setForeground(Color.WHITE);
        brandDescription.setFont(
                new Font("SansSerif", Font.PLAIN, 16));

        brandDescription.setHorizontalAlignment(
                SwingConstants.CENTER);

        brandGbc.gridy = 0;
        brandingPanel.add(brandTitle, brandGbc);

        brandGbc.gridy = 1;
        brandingPanel.add(brandSubtitle, brandGbc);

        brandGbc.gridy = 2;
        brandingPanel.add(brandDescription, brandGbc);

        // Right login panel
        JPanel loginPanel = new JPanel(new GridBagLayout());
        loginPanel.setBackground(Color.WHITE);

        loginPanel.setBorder(
                BorderFactory.createEmptyBorder(35, 45, 35, 45));

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(9, 0, 9, 0);

        JLabel welcomeLabel = new JLabel("Welcome Back");
        welcomeLabel.setFont(
                new Font("SansSerif", Font.BOLD, 30));

        welcomeLabel.setForeground(new Color(25, 45, 75));

        JLabel instructionLabel = new JLabel(
                "Sign in to access your parking account");

        instructionLabel.setFont(
                new Font("SansSerif", Font.PLAIN, 14));

        instructionLabel.setForeground(Color.GRAY);

        JLabel identifierLabel = new JLabel("Student / Staff ID");
        identifierLabel.setFont(
                new Font("SansSerif", Font.BOLD, 14));

        identifierField = new JTextField();
        identifierField.setFont(
                new Font("SansSerif", Font.PLAIN, 15));

        identifierField.setPreferredSize(
                new Dimension(300, 42));

        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setFont(
                new Font("SansSerif", Font.BOLD, 14));

        passwordField = new JPasswordField();
        passwordField.setFont(
                new Font("SansSerif", Font.PLAIN, 15));

        passwordField.setPreferredSize(
                new Dimension(300, 42));

        JButton loginButton = new JButton("SIGN IN");
        loginButton.setFont(
                new Font("SansSerif", Font.BOLD, 15));

        loginButton.setForeground(Color.WHITE);
        loginButton.setBackground(new Color(25, 65, 120));

        loginButton.setPreferredSize(
                new Dimension(300, 45));

        loginButton.setFocusPainted(false);

        JButton registerButton = new JButton(
                "CREATE NEW ACCOUNT");

        registerButton.setFont(
                new Font("SansSerif", Font.BOLD, 13));

        registerButton.setForeground(
                new Color(25, 65, 120));

        registerButton.setFocusPainted(false);

        JLabel registerLabel = new JLabel(
                "Don't have an account?",
                SwingConstants.CENTER);

        registerLabel.setForeground(Color.GRAY);
        registerLabel.setFont(
                new Font("SansSerif", Font.PLAIN, 13));

        JLabel footerLabel = new JLabel(
                "UTeM Smart Parking System",
                SwingConstants.CENTER);

        footerLabel.setForeground(Color.GRAY);
        footerLabel.setFont(
                new Font("SansSerif", Font.PLAIN, 12));

        // Add components
        gbc.gridy = 0;
        loginPanel.add(welcomeLabel, gbc);

        gbc.gridy = 1;
        loginPanel.add(instructionLabel, gbc);

        gbc.gridy = 2;
        loginPanel.add(identifierLabel, gbc);

        gbc.gridy = 3;
        loginPanel.add(identifierField, gbc);

        gbc.gridy = 4;
        loginPanel.add(passwordLabel, gbc);

        gbc.gridy = 5;
        loginPanel.add(passwordField, gbc);

        gbc.gridy = 6;
        gbc.insets = new Insets(22, 0, 8, 0);
        loginPanel.add(loginButton, gbc);

        gbc.gridy = 7;
        gbc.insets = new Insets(8, 0, 3, 0);
        loginPanel.add(registerLabel, gbc);

        gbc.gridy = 8;
        gbc.insets = new Insets(3, 0, 8, 0);
        loginPanel.add(registerButton, gbc);

        gbc.gridy = 9;
        gbc.insets = new Insets(15, 0, 0, 0);
        loginPanel.add(footerLabel, gbc);

        // Login button action
        loginButton.addActionListener(e -> login());

        // Allow Enter key to sign in
        passwordField.addActionListener(e -> login());

        // Registration button action
        registerButton.addActionListener(e -> {
            new RegisterFrame().setVisible(true);
            dispose();
        });

        // Add panels
        mainPanel.add(brandingPanel, BorderLayout.WEST);
        mainPanel.add(loginPanel, BorderLayout.CENTER);

        brandingPanel.setPreferredSize(
                new Dimension(380, 650));

        add(mainPanel);
    }

    private void login() {

        String identifier = identifierField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (identifier.isEmpty() || password.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter your Student / Staff ID and password.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        try {

            User user = authService.login(identifier, password);

            if (user == null) {

                JOptionPane.showMessageDialog(
                        this,
                        "Invalid ID or password, or your account is inactive.",
                        "Login Failed",
                        JOptionPane.ERROR_MESSAGE
                );

                passwordField.setText("");
                passwordField.requestFocus();

                return;
            }

            // Record successful login activity
            try {

                activityLogController.recordActivity(
                        user.getUserId(),
                        "LOGIN",
                        "User logged in successfully."
                );

            } catch (SQLException logException) {

                logException.printStackTrace();

                JOptionPane.showMessageDialog(
                        this,
                        "Login successful, but activity log "
                        + "could not be recorded.",
                        "Activity Log Warning",
                        JOptionPane.WARNING_MESSAGE
                );
            }

            JOptionPane.showMessageDialog(
                    this,
                    "Welcome, " + user.getFullName() + "!",
                    "Login Successful",
                    JOptionPane.INFORMATION_MESSAGE
            );

            new DashboardFrame(user).setVisible(true);
            dispose();

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to connect to the database.\n"
                    + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
