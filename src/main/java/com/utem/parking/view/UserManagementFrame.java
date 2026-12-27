
package com.utem.parking.view;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JPasswordField;
import javax.swing.table.DefaultTableModel;

import com.utem.parking.controller.UserController;
import com.utem.parking.model.User;

public class UserManagementFrame extends JFrame {

    private final User currentUser;
    private final UserController userController;

    private JTable userTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    public UserManagementFrame(User currentUser) {

        this.currentUser = currentUser;
        this.userController = new UserController();

        setTitle("User Management");
        setSize(1050, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        createTable();
        createTopPanel();
        createButtonPanel();

        loadUsers();

        setVisible(true);
    }

    private void createTable() {

        String[] columns = {
            "User ID",
            "User Identifier",
            "Full Name",
            "Email",
            "Role",
            "Account Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        userTable = new JTable(tableModel);
        userTable.setRowHeight(25);
        userTable.setSelectionMode(
                javax.swing.ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(userTable);
        scrollPane.setBorder(
                BorderFactory.createTitledBorder("Registered Users"));

        add(scrollPane, BorderLayout.CENTER);
    }

    private void createTopPanel() {

        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));

        JLabel titleLabel = new JLabel("User Management");
        titleLabel.setFont(
                new java.awt.Font("Arial", java.awt.Font.BOLD, 20));

        JPanel searchPanel = new JPanel();

        searchField = new JTextField(22);

        JButton searchButton = new JButton("Search");
        JButton refreshButton = new JButton("Refresh");

        searchButton.addActionListener(e -> searchUsers());
        refreshButton.addActionListener(e -> {
            searchField.setText("");
            loadUsers();
        });

        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(refreshButton);

        panel.add(titleLabel, BorderLayout.WEST);
        panel.add(searchPanel, BorderLayout.EAST);

        add(panel, BorderLayout.NORTH);
    }

    private void createButtonPanel() {

        JPanel panel = new JPanel();

        JButton addButton = new JButton("Add User");
        JButton updateButton = new JButton("Update User");
        JButton deleteButton = new JButton("Deactivate User");
        JButton closeButton = new JButton("Close");

        addButton.addActionListener(e -> addUser());
        updateButton.addActionListener(e -> updateUser());
        deleteButton.addActionListener(e -> deleteUser());
        closeButton.addActionListener(e -> dispose());

        panel.add(addButton);
        panel.add(updateButton);
        panel.add(deleteButton);
        panel.add(closeButton);

        add(panel, BorderLayout.SOUTH);
    }

    private void loadUsers() {

        try {
            List<User> users =
                    userController.getAllUsers(currentUser);

            displayUsers(users);

        } catch (SQLException | IllegalArgumentException e) {
            showError("Unable to load users: " + e.getMessage());
        }
    }

    private void searchUsers() {

        try {
            List<User> users = userController.searchUsers(
                    searchField.getText(), currentUser);

            displayUsers(users);

        } catch (SQLException | IllegalArgumentException e) {
            showError("Search failed: " + e.getMessage());
        }
    }

    private void displayUsers(List<User> users) {

        tableModel.setRowCount(0);

        for (User user : users) {

            Object[] row = {
                user.getUserId(),
                user.getUserIdentifier(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                user.getAccountStatus()
            };

            tableModel.addRow(row);
        }
    }

    private void addUser() {

        JTextField identifierField = new JTextField();
        JTextField nameField = new JTextField();
        JTextField emailField = new JTextField();
        JPasswordField passwordField = new JPasswordField();

        JComboBox<String> roleCombo = new JComboBox<>(
                new String[]{"STUDENT", "STAFF"});

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));

        panel.add(new JLabel("User Identifier:"));
        panel.add(identifierField);

        panel.add(new JLabel("Full Name:"));
        panel.add(nameField);

        panel.add(new JLabel("Email:"));
        panel.add(emailField);

        panel.add(new JLabel("Password (minimum 8 characters):"));
        panel.add(passwordField);

        panel.add(new JLabel("Role:"));
        panel.add(roleCombo);

        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Add New User",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String password = new String(passwordField.getPassword());

        try {

            boolean created = userController.createUser(
                    identifierField.getText(),
                    nameField.getText(),
                    emailField.getText(),
                    password,
                    (String) roleCombo.getSelectedItem(),
                    currentUser);

            if (created) {
                JOptionPane.showMessageDialog(
                        this, "User created successfully.");
                loadUsers();
            }

        } catch (SQLException e) {
            showError(
                    "Unable to create user. Please check whether the "
                    + "User ID or email already exists.\n"
                    + e.getMessage());

        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        }
    }

    private void updateUser() {

        int selectedRow = userTable.getSelectedRow();

        if (selectedRow == -1) {
            showError("Please select a user to update.");
            return;
        }

        int userId = (int) tableModel.getValueAt(selectedRow, 0);
        String identifier =
                tableModel.getValueAt(selectedRow, 1).toString();
        String currentName =
                tableModel.getValueAt(selectedRow, 2).toString();
        String currentEmail =
                tableModel.getValueAt(selectedRow, 3).toString();
        String currentRole =
                tableModel.getValueAt(selectedRow, 4).toString();
        String currentStatus =
                tableModel.getValueAt(selectedRow, 5).toString();

        JTextField nameField = new JTextField(currentName);
        JTextField emailField = new JTextField(currentEmail);

        JComboBox<String> roleCombo = new JComboBox<>(
                new String[]{"STUDENT", "STAFF", "ADMIN"});
        roleCombo.setSelectedItem(currentRole);

        JComboBox<String> statusCombo = new JComboBox<>(
                new String[]{"ACTIVE", "INACTIVE"});
        statusCombo.setSelectedItem(currentStatus);

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));

        panel.add(new JLabel("User Identifier:"));
        panel.add(new JLabel(identifier));

        panel.add(new JLabel("Full Name:"));
        panel.add(nameField);

        panel.add(new JLabel("Email:"));
        panel.add(emailField);

        panel.add(new JLabel("Role:"));
        panel.add(roleCombo);

        panel.add(new JLabel("Account Status:"));
        panel.add(statusCombo);

        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Update User",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        User selectedUser = new User();
        selectedUser.setUserId(userId);
        selectedUser.setUserIdentifier(identifier);
        selectedUser.setRole(currentRole);
        selectedUser.setAccountStatus(currentStatus);

        try {

            boolean updated = userController.updateUser(
                    selectedUser,
                    nameField.getText(),
                    emailField.getText(),
                    (String) roleCombo.getSelectedItem(),
                    (String) statusCombo.getSelectedItem(),
                    currentUser);

            if (updated) {
                JOptionPane.showMessageDialog(
                        this, "User updated successfully.");
                loadUsers();
            } else {
                showError("No user record was updated.");
            }

        } catch (SQLException | IllegalArgumentException e) {
            showError("Unable to update user: " + e.getMessage());
        }
    }

    private void deleteUser() {

        int selectedRow = userTable.getSelectedRow();

        if (selectedRow == -1) {
            showError("Please select a user to deactivate.");
            return;
        }

        int userId = (int) tableModel.getValueAt(selectedRow, 0);
        String identifier =
                tableModel.getValueAt(selectedRow, 1).toString();
        String fullName =
                tableModel.getValueAt(selectedRow, 2).toString();

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Deactivate this user?\n\n"
                + "User ID: " + identifier
                + "\nName: " + fullName,
                "Confirm Deactivation",
                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            boolean deleted =
                    userController.deleteUser(userId, currentUser);

            if (deleted) {
                JOptionPane.showMessageDialog(
                        this, "User deactivated successfully.");
                loadUsers();
            } else {
                showError("User could not be deactivated.");
            }

        } catch (SQLException | IllegalArgumentException e) {
            showError("Unable to deactivate user: " + e.getMessage());
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "User Management",
                JOptionPane.ERROR_MESSAGE);
    }
}
