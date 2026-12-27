
package com.utem.parking.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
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

import com.utem.parking.service.AuthService;

public class RegisterFrame extends JFrame {

    private final JTextField identifierField;
    private final JTextField fullNameField;
    private final JTextField emailField;
    private final JPasswordField passwordField;
    private final JPasswordField confirmPasswordField;

    private final AuthService authService;

    public RegisterFrame() {
        authService = new AuthService();

        setTitle("UTeM Smart Parking - Create Account");
        setSize(550, 680);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(30, 45, 30, 45));

        JLabel titleLabel = new JLabel(
                "Create Your Account", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 27));
        titleLabel.setForeground(new Color(20, 45, 85));

        JLabel subtitleLabel = new JLabel(
                "Register for UTeM Smart Parking",
                SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 14));

        JPanel headingPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        headingPanel.setBackground(Color.WHITE);
        headingPanel.add(titleLabel);
        headingPanel.add(subtitleLabel);

        identifierField = new JTextField();
        fullNameField = new JTextField();
        emailField = new JTextField();
        passwordField = new JPasswordField();
        confirmPasswordField = new JPasswordField();

        JPanel formPanel = new JPanel(new GridLayout(10, 1, 5, 5));
        formPanel.setBackground(Color.WHITE);

        addField(formPanel, "Student ID", identifierField);
        addField(formPanel, "Full Name", fullNameField);
        addField(formPanel, "Email Address", emailField);
        addField(formPanel, "Password (minimum 8 characters)", passwordField);
        addField(formPanel, "Confirm Password", confirmPasswordField);

        JButton registerButton = new JButton("Create Account");
        registerButton.setFont(new Font("Arial", Font.BOLD, 15));
        registerButton.setBackground(new Color(25, 75, 135));
        registerButton.setForeground(Color.WHITE);
        registerButton.setFocusPainted(false);
        registerButton.setPreferredSize(new Dimension(200, 42));

        JButton backButton = new JButton("Back to Login");
        backButton.setFont(new Font("Arial", Font.PLAIN, 13));
        backButton.setFocusPainted(false);

        JPanel buttonPanel = new JPanel(new GridLayout(2, 1, 8, 8));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.add(registerButton);
        buttonPanel.add(backButton);

        registerButton.addActionListener(e -> registerAccount());

        backButton.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });

        mainPanel.add(headingPanel, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void addField(JPanel panel, String labelText,
                          java.awt.Component input) {
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Arial", Font.BOLD, 13));

        panel.add(label);
        panel.add(input);

        input.setPreferredSize(new Dimension(400, 32));
    }

    private void registerAccount() {
        String identifier = identifierField.getText().trim();
        String fullName = fullNameField.getText().trim();
        String email = emailField.getText().trim();

        String password = new String(passwordField.getPassword());
        String confirmPassword =
                new String(confirmPasswordField.getPassword());

        try {
            boolean success = authService.register(
                    identifier,
                    fullName,
                    email,
                    password,
                    confirmPassword
            );

            if (success) {
                JOptionPane.showMessageDialog(
                        this,
                        "Account created successfully!\nYou can now log in.",
                        "Registration Successful",
                        JOptionPane.INFORMATION_MESSAGE
                );

                new LoginFrame().setVisible(true);
                dispose();
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Registration failed. Please try again.",
                        "Registration Failed",
                        JOptionPane.ERROR_MESSAGE
                );
            }

        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Invalid Registration",
                    JOptionPane.WARNING_MESSAGE
            );

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Database error: " + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
