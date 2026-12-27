
package com.utem.parking.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import com.utem.parking.controller.NotificationController;
import com.utem.parking.model.ParkingNotification;
import com.utem.parking.model.User;

public class NotificationManagementFrame extends JFrame {

    private final User currentUser;
    private final NotificationController controller;

    private JTable notificationTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    private JButton refreshButton;
    private JButton markReadButton;
    private JButton markAllReadButton;
    private JButton createButton;
    private JButton deleteButton;

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH.mm");

    public NotificationManagementFrame(User currentUser) {

        this.currentUser = currentUser;
        this.controller = new NotificationController();

        setTitle("Notification Management");
        setSize(950, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        initializeComponents();
        loadNotifications();

        setVisible(true);
    }

    private void initializeComponents() {

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setBorder(BorderFactory.createEmptyBorder(
                10, 10, 5, 10));

        JLabel titleLabel = new JLabel("Notification Management");
        titleLabel.setFont(titleLabel.getFont().deriveFont(20f));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        searchField = new JTextField(18);

        JButton searchButton = new JButton("Search");

        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);

        topPanel.add(titleLabel, BorderLayout.WEST);
        topPanel.add(searchPanel, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new String[]{
                    "Notification ID",
                    "User ID",
                    "Title",
                    "Message",
                    "Read Status",
                    "Created At"
                }, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        notificationTable = new JTable(tableModel);
        notificationTable.setRowHeight(25);
        notificationTable.setAutoResizeMode(
                JTable.AUTO_RESIZE_ALL_COLUMNS);

        add(new JScrollPane(notificationTable), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout());

        refreshButton = new JButton("Refresh");
        markReadButton = new JButton("Mark as Read");
        markAllReadButton = new JButton("Mark All as Read");
        createButton = new JButton("Create Notification");
        deleteButton = new JButton("Delete");

        buttonPanel.add(refreshButton);
        buttonPanel.add(markReadButton);
        buttonPanel.add(markAllReadButton);

        if (isAdmin()) {
            buttonPanel.add(createButton);
            buttonPanel.add(deleteButton);
        }

        add(buttonPanel, BorderLayout.SOUTH);

        refreshButton.addActionListener(e -> loadNotifications());

        searchButton.addActionListener(e -> searchNotifications());

        markReadButton.addActionListener(e -> markSelectedAsRead());

        markAllReadButton.addActionListener(e -> markAllAsRead());

        createButton.addActionListener(e -> createNotification());

        deleteButton.addActionListener(e -> deleteNotification());
    }

    private void loadNotifications() {

        try {
            List<ParkingNotification> notifications =
                    controller.getNotifications(currentUser);

            displayNotifications(notifications);

        } catch (SQLException | RuntimeException ex) {
            showError("Unable to load notifications: " + ex.getMessage());
        }
    }

    private void searchNotifications() {

        if (!isAdmin()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Search is available for Admin only.",
                    "Access Denied",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            List<ParkingNotification> notifications =
                    controller.searchNotifications(
                            searchField.getText(), currentUser);

            displayNotifications(notifications);

        } catch (SQLException | RuntimeException ex) {
            showError("Search failed: " + ex.getMessage());
        }
    }

    private void displayNotifications(
            List<ParkingNotification> notifications) {

        tableModel.setRowCount(0);

        for (ParkingNotification notification : notifications) {

            String createdAt = "";

            if (notification.getCreatedAt() != null) {
                createdAt = notification.getCreatedAt()
                        .format(DATE_FORMAT);
            }

            tableModel.addRow(new Object[]{
                notification.getNotificationId(),
                notification.getUserId(),
                notification.getTitle(),
                notification.getMessage(),
                notification.isRead() ? "READ" : "UNREAD",
                createdAt
            });
        }
    }

    private void markSelectedAsRead() {

        int selectedRow = notificationTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a notification first.");
            return;
        }

        int notificationId = (int) tableModel.getValueAt(
                selectedRow, 0);

        try {
            boolean success = controller.markAsRead(
                    notificationId, currentUser);

            if (success) {
                JOptionPane.showMessageDialog(
                        this, "Notification marked as read.");
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Notification is already read or unavailable.");
            }

            loadNotifications();

        } catch (SQLException | RuntimeException ex) {
            showError("Unable to update notification: "
                    + ex.getMessage());
        }
    }

    private void markAllAsRead() {

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Mark all your notifications as read?",
                "Confirm",
                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            controller.markAllAsRead(currentUser);

            JOptionPane.showMessageDialog(
                    this, "All notifications marked as read.");

            loadNotifications();

        } catch (SQLException | RuntimeException ex) {
            showError("Unable to update notifications: "
                    + ex.getMessage());
        }
    }

    private void createNotification() {

        JTextField userIdField = new JTextField();
        JTextField titleField = new JTextField();
        JTextField messageField = new JTextField();

        JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));

        panel.add(new JLabel("Target User ID:"));
        panel.add(userIdField);

        panel.add(new JLabel("Notification Title:"));
        panel.add(titleField);

        panel.add(new JLabel("Message:"));
        panel.add(messageField);

        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Create Notification",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            int userId = Integer.parseInt(
                    userIdField.getText().trim());

            boolean success = controller.createNotification(
                    userId,
                    titleField.getText(),
                    messageField.getText(),
                    currentUser);

            if (success) {
                JOptionPane.showMessageDialog(
                        this, "Notification created successfully.");
                loadNotifications();
            } else {
                JOptionPane.showMessageDialog(
                        this, "Notification could not be created.");
            }

        } catch (NumberFormatException ex) {
            showError("Please enter a valid User ID.");

        } catch (SQLException | RuntimeException ex) {
            showError("Unable to create notification: "
                    + ex.getMessage());
        }
    }

    private void deleteNotification() {

        int selectedRow = notificationTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a notification first.");
            return;
        }

        int notificationId = (int) tableModel.getValueAt(
                selectedRow, 0);

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Permanently delete this notification?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            boolean success = controller.deleteNotification(
                    notificationId, currentUser);

            if (success) {
                JOptionPane.showMessageDialog(
                        this, "Notification deleted successfully.");
            } else {
                JOptionPane.showMessageDialog(
                        this, "Notification could not be deleted.");
            }

            loadNotifications();

        } catch (SQLException | RuntimeException ex) {
            showError("Unable to delete notification: "
                    + ex.getMessage());
        }
    }

    private boolean isAdmin() {
        return currentUser.getRole() != null
                && currentUser.getRole().equalsIgnoreCase("ADMIN");
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "Error",
                JOptionPane.ERROR_MESSAGE);
    }
}
