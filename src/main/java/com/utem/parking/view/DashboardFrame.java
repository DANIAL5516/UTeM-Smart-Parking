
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
import javax.swing.SwingConstants;

import com.utem.parking.controller.DashboardController;
import com.utem.parking.model.User;

public class DashboardFrame extends JFrame {

    private final User user;
    private final DashboardController controller;

    private JLabel totalSlotsValue;
    private JLabel availableSlotsValue;
    private JLabel occupiedSlotsValue;
    private JLabel reservationsValue;

    public DashboardFrame(User user) {

        this.user = user;
        this.controller = new DashboardController();

        setTitle("UTeM Smart Parking - Dashboard");
        setSize(1100, 700);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(245, 247, 250));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(20, 45, 85));
        headerPanel.setBorder(
                BorderFactory.createEmptyBorder(20, 30, 20, 30));

        JLabel titleLabel = new JLabel("UTeM SMART PARKING");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 23));
        titleLabel.setForeground(Color.WHITE);

        JLabel userLabel = new JLabel(
                user.getFullName() + "  |  " + user.getRole());

        userLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        userLabel.setForeground(Color.WHITE);

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(userLabel, BorderLayout.EAST);

        // Main content
        JPanel contentPanel = new JPanel(new BorderLayout(15, 20));
        contentPanel.setBackground(new Color(245, 247, 250));
        contentPanel.setBorder(
                BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JPanel headingPanel = new JPanel(new BorderLayout());
        headingPanel.setBackground(new Color(245, 247, 250));

        JLabel welcomeLabel = new JLabel(
                "Welcome, " + user.getFullName());

        welcomeLabel.setFont(
                new Font("SansSerif", Font.BOLD, 25));
        welcomeLabel.setForeground(new Color(25, 45, 75));

        JLabel descriptionLabel = new JLabel(
                "Parking overview and management");

        descriptionLabel.setFont(
                new Font("SansSerif", Font.PLAIN, 14));
        descriptionLabel.setForeground(Color.GRAY);

        JPanel headingText = new JPanel(
                new GridLayout(2, 1, 3, 3));

        headingText.setBackground(new Color(245, 247, 250));
        headingText.add(welcomeLabel);
        headingText.add(descriptionLabel);

        headingPanel.add(headingText, BorderLayout.WEST);

        // Statistics cards
        JPanel statisticsPanel = new JPanel(
                new GridLayout(1, 4, 15, 15));

        statisticsPanel.setBackground(new Color(245, 247, 250));

        totalSlotsValue = new JLabel("0", SwingConstants.CENTER);
        availableSlotsValue = new JLabel("0", SwingConstants.CENTER);
        occupiedSlotsValue = new JLabel("0", SwingConstants.CENTER);
        reservationsValue = new JLabel("0", SwingConstants.CENTER);

        statisticsPanel.add(createCard(
                "TOTAL PARKING SLOTS",
                totalSlotsValue,
                new Color(40, 90, 160)));

        statisticsPanel.add(createCard(
                "AVAILABLE SLOTS",
                availableSlotsValue,
                new Color(35, 135, 90)));

        statisticsPanel.add(createCard(
                "OCCUPIED SLOTS",
                occupiedSlotsValue,
                new Color(190, 75, 65)));

        statisticsPanel.add(createCard(
                "TOTAL RESERVATIONS",
                reservationsValue,
                new Color(130, 90, 170)));

        // Navigation menu
        JPanel menuPanel = new JPanel(
                new GridLayout(0, 2, 15, 15));

        menuPanel.setBackground(new Color(245, 247, 250));
        menuPanel.setBorder(
                BorderFactory.createTitledBorder("System Menu"));

        if ("ADMIN".equalsIgnoreCase(user.getRole())) {

            addMenuButton(menuPanel, "User Management");
            addMenuButton(menuPanel, "Vehicle Management");
            addMenuButton(menuPanel, "Parking Area Management");
            addMenuButton(menuPanel, "Parking Slot Management");
            addMenuButton(menuPanel, "Reservation Management");
            addMenuButton(menuPanel, "Parking Session Management");
            addMenuButton(menuPanel, "Notification Management");
            addMenuButton(menuPanel, "Reports & Analytics");
            addMenuButton(menuPanel, "QR Code Scanner");
            addMenuButton(menuPanel, "Activity Log Management");

        } else {

            addMenuButton(menuPanel, "View Parking Availability");
            addMenuButton(menuPanel, "Find Recommended Parking");
            addMenuButton(menuPanel, "My Reservations");
            addMenuButton(menuPanel, "My Parking History");
            addMenuButton(menuPanel, "My Notifications");
        }

        // Refresh button
        JButton refreshButton = new JButton("REFRESH DASHBOARD");

        refreshButton.setFont(
                new Font("SansSerif", Font.BOLD, 13));
        refreshButton.setFocusPainted(false);
        refreshButton.addActionListener(
                e -> loadDashboardData());

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(new Color(245, 247, 250));
        bottomPanel.add(refreshButton, BorderLayout.WEST);

        // Logout button
        JButton logoutButton = new JButton("LOGOUT");

        logoutButton.setFont(
                new Font("SansSerif", Font.BOLD, 13));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setBackground(new Color(170, 55, 55));
        logoutButton.setFocusPainted(false);
        logoutButton.addActionListener(e -> logout());

        bottomPanel.add(logoutButton, BorderLayout.EAST);

        // Arrange dashboard components
        JPanel centerPanel = new JPanel(
                new BorderLayout(15, 25));

        centerPanel.setBackground(new Color(245, 247, 250));

        centerPanel.add(headingPanel, BorderLayout.NORTH);
        centerPanel.add(statisticsPanel, BorderLayout.CENTER);
        centerPanel.add(menuPanel, BorderLayout.SOUTH);

        contentPanel.add(centerPanel, BorderLayout.CENTER);
        contentPanel.add(bottomPanel, BorderLayout.SOUTH);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(contentPanel, BorderLayout.CENTER);

        add(mainPanel);

        loadDashboardData();
    }

    // Create statistics card
    private JPanel createCard(
            String title, JLabel value, Color color) {

        JPanel card = new JPanel(
                new BorderLayout(5, 15));

        card.setBackground(Color.WHITE);

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(
                                0, 5, 0, 0, color),
                        BorderFactory.createEmptyBorder(
                                20, 10, 20, 10)
                )
        );

        JLabel titleLabel = new JLabel(
                title, SwingConstants.CENTER);

        titleLabel.setFont(
                new Font("SansSerif", Font.BOLD, 12));
        titleLabel.setForeground(Color.GRAY);

        value.setFont(
                new Font("SansSerif", Font.BOLD, 32));
        value.setForeground(color);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);

        return card;
    }

    // Navigation menu button
    private void addMenuButton(
            JPanel panel, String title) {

        JButton button = new JButton(title);

        button.setFont(
                new Font("SansSerif", Font.BOLD, 14));

        button.setPreferredSize(
                new Dimension(200, 55));

        button.setFocusPainted(false);

        button.addActionListener(e -> {

            if ("Parking Slot Management".equals(title)) {

                new ParkingSlotManagementFrame(user).setVisible(true);

            } else if ("Parking Area Management".equals(title)) {

                new ParkingAreaManagementFrame(user).setVisible(true);

            } else if ("Vehicle Management".equals(title)) {

                new VehicleManagementFrame(user).setVisible(true);

            } else if ("Reservation Management".equals(title)
                    || "My Reservations".equals(title)) {

                new ReservationManagementFrame(user);

            } else if ("Parking Session Management".equals(title)) {

                // Pass current user to Parking Session Management
                new ParkingSessionManagementFrame(user);

            } else if ("Notification Management".equals(title)
                    || "My Notifications".equals(title)) {

                new NotificationManagementFrame(user);

            } else if ("User Management".equals(title)) {

                new UserManagementFrame(user);

            } else if ("View Parking Availability".equals(title)) {

                new ParkingAvailabilityFrame(user);

            } else if ("Find Recommended Parking".equals(title)) {

                new ParkingRecommendationFrame(user);

            } else if ("My Parking History".equals(title)) {

                new ParkingHistoryFrame(user);

            } else if ("Reports & Analytics".equals(title)) {

                new ReportsAnalyticsFrame(user);

            } else if ("QR Code Scanner".equals(title)) {

                new QRCodeScannerFrame(user);

            } else if ("Activity Log Management".equals(title)) {

                new ActivityLogManagementFrame(user);

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        title + " module will be implemented in the next stage.",
                        "Module",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }
        });

        panel.add(button);
    }

    // Load dashboard statistics
    private void loadDashboardData() {

        try {

            totalSlotsValue.setText(
                    String.valueOf(controller.getTotalSlots()));

            availableSlotsValue.setText(
                    String.valueOf(controller.getAvailableSlots()));

            occupiedSlotsValue.setText(
                    String.valueOf(controller.getOccupiedSlots()));

            reservationsValue.setText(
                    String.valueOf(controller.getTotalReservations()));

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load dashboard information.\n"
                            + ex.getMessage(),
                    "Dashboard Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Logout
    private void logout() {

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to log out?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {

            new LoginFrame().setVisible(true);
            dispose();
        }
    }
}
