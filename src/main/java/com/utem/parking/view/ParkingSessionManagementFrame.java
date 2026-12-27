
package com.utem.parking.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import com.utem.parking.controller.ParkingSessionController;
import com.utem.parking.model.ParkingSession;
import com.utem.parking.model.User;

public class ParkingSessionManagementFrame extends JFrame {

    private final ParkingSessionController controller;
    private final User currentUser;

    private JTable sessionTable;
    private DefaultTableModel tableModel;

    private final DateTimeFormatter formatter =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    public ParkingSessionManagementFrame(User currentUser) {

        if (currentUser == null) {
            throw new IllegalArgumentException(
                    "User information is required.");
        }

        this.currentUser = currentUser;
        this.controller = new ParkingSessionController();

        setTitle("Parking Session Management");
        setSize(950, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        setLayout(new BorderLayout(10, 10));

        // Table
        String[] columns = {
                "Session ID",
                "Reservation ID",
                "Check In Time",
                "Check Out Time",
                "Session Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        sessionTable = new JTable(tableModel);
        sessionTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        sessionTable.setRowHeight(25);

        add(new JScrollPane(sessionTable), BorderLayout.CENTER);

        // Buttons
        JButton checkInButton = new JButton("Check In");
        JButton checkOutButton = new JButton("Check Out");
        JButton refreshButton = new JButton("Refresh");
        JButton closeButton = new JButton("Close");

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 12, 10));

        buttonPanel.add(checkInButton);
        buttonPanel.add(checkOutButton);
        buttonPanel.add(refreshButton);
        buttonPanel.add(closeButton);

        add(buttonPanel, BorderLayout.SOUTH);

        checkInButton.addActionListener(
                e -> performCheckIn());

        checkOutButton.addActionListener(
                e -> performCheckOut());

        refreshButton.addActionListener(
                e -> loadSessions());

        closeButton.addActionListener(
                e -> dispose());

        loadSessions();

        setVisible(true);
    }

    // Load all parking sessions
    private void loadSessions() {

        tableModel.setRowCount(0);

        try {

            List<ParkingSession> sessions =
                    controller.getAllSessions();

            for (ParkingSession session : sessions) {

                Object[] row = {
                        session.getSessionId(),
                        session.getReservationId(),
                        formatDateTime(session.getCheckInTime()),
                        formatDateTime(session.getCheckOutTime()),
                        session.getSessionStatus()
                };

                tableModel.addRow(row);
            }

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load parking sessions.\n"
                            + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Check In
    private void performCheckIn() {

        Integer sessionId = getSelectedSessionId();

        if (sessionId == null) {
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Confirm Check In for Session ID: " + sessionId + "?",
                "Confirm Check In",
                JOptionPane.YES_NO_OPTION
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            boolean success = controller.checkIn(
                    sessionId, currentUser);

            if (success) {

                JOptionPane.showMessageDialog(
                        this,
                        "Parking Check In successful.",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE
                );

                loadSessions();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Check In failed. Please check the session status.",
                        "Check In Failed",
                        JOptionPane.WARNING_MESSAGE
                );
            }

        } catch (SQLException | RuntimeException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to perform Check In.\n"
                            + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Check Out
    private void performCheckOut() {

        Integer sessionId = getSelectedSessionId();

        if (sessionId == null) {
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Confirm Check Out for Session ID: " + sessionId + "?",
                "Confirm Check Out",
                JOptionPane.YES_NO_OPTION
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            boolean success = controller.checkOut(
                    sessionId, currentUser);

            if (success) {

                JOptionPane.showMessageDialog(
                        this,
                        "Parking Check Out successful.",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE
                );

                loadSessions();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Check Out failed. Please check the session status.",
                        "Check Out Failed",
                        JOptionPane.WARNING_MESSAGE
                );
            }

        } catch (SQLException | RuntimeException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to perform Check Out.\n"
                            + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Get selected session ID
    private Integer getSelectedSessionId() {

        int selectedRow = sessionTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a parking session first.",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE
            );

            return null;
        }

        return Integer.valueOf(
                tableModel.getValueAt(selectedRow, 0).toString());
    }

    // Format date and time
    private String formatDateTime(LocalDateTime dateTime) {

        if (dateTime == null) {
            return "-";
        }

        return dateTime.format(formatter);
    }
}
