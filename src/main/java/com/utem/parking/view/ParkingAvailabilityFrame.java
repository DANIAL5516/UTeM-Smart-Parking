
package com.utem.parking.view;

import java.awt.BorderLayout;
import java.awt.Font;
import java.sql.SQLException;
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

import com.utem.parking.controller.ParkingAvailabilityController;
import com.utem.parking.model.ParkingAvailability;
import com.utem.parking.model.User;

public class ParkingAvailabilityFrame extends JFrame {

    private final User currentUser;
    private final ParkingAvailabilityController controller;

    private JTable availabilityTable;
    private DefaultTableModel tableModel;

    private JTextField searchField;
    private JLabel totalLabel;
    private JLabel availableLabel;
    private JLabel occupiedLabel;

    public ParkingAvailabilityFrame(User currentUser) {

        this.currentUser = currentUser;
        this.controller = new ParkingAvailabilityController();

        setTitle("View Parking Availability");
        setSize(950, 580);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        createHeader();
        createSummaryPanel();
        createTable();
        createButtonPanel();

        loadAvailability();

        setVisible(true);
    }

    private void createHeader() {

        JPanel headerPanel = new JPanel(new BorderLayout(10, 10));
        headerPanel.setBorder(
                BorderFactory.createEmptyBorder(15, 15, 10, 15));

        JLabel titleLabel = new JLabel("Parking Availability");
        titleLabel.setFont(
                new Font("Arial", Font.BOLD, 22));

        JPanel searchPanel = new JPanel();

        searchField = new JTextField(20);

        JButton searchButton = new JButton("Search");

        searchButton.addActionListener(e -> searchAvailability());

        searchField.addActionListener(e -> searchAvailability());

        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(searchPanel, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);
    }

    private void createSummaryPanel() {

        JPanel summaryPanel = new JPanel();

        totalLabel = new JLabel("Total Slots: 0");
        availableLabel = new JLabel("Available: 0");
        occupiedLabel = new JLabel("Occupied: 0");

        totalLabel.setFont(new Font("Arial", Font.BOLD, 14));
        availableLabel.setFont(new Font("Arial", Font.BOLD, 14));
        occupiedLabel.setFont(new Font("Arial", Font.BOLD, 14));

        summaryPanel.add(totalLabel);
        summaryPanel.add(new JLabel("     |     "));
        summaryPanel.add(availableLabel);
        summaryPanel.add(new JLabel("     |     "));
        summaryPanel.add(occupiedLabel);

        add(summaryPanel, BorderLayout.BEFORE_FIRST_LINE);
    }

    private void createTable() {

        String[] columns = {
            "Slot ID",
            "Parking Area",
            "Slot Code",
            "Slot Type",
            "Parking Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        availabilityTable = new JTable(tableModel);
        availabilityTable.setRowHeight(28);
        availabilityTable.setAutoCreateRowSorter(true);

        JScrollPane scrollPane = new JScrollPane(availabilityTable);

        scrollPane.setBorder(
                BorderFactory.createTitledBorder(
                        "Current Parking Availability"));

        add(scrollPane, BorderLayout.CENTER);
    }

    private void createButtonPanel() {

        JPanel buttonPanel = new JPanel();

        JButton refreshButton = new JButton("Refresh");
        JButton clearButton = new JButton("Clear Search");
        JButton closeButton = new JButton("Close");

        refreshButton.addActionListener(e -> loadAvailability());

        clearButton.addActionListener(e -> {
            searchField.setText("");
            loadAvailability();
        });

        closeButton.addActionListener(e -> dispose());

        buttonPanel.add(refreshButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(closeButton);

        buttonPanel.setBorder(
                BorderFactory.createEmptyBorder(5, 10, 10, 10));

        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void loadAvailability() {

        try {

            List<ParkingAvailability> slots =
                    controller.getAllAvailability(currentUser);

            displayAvailability(slots);

        } catch (SQLException | IllegalArgumentException e) {

            showError("Unable to load parking availability:\n"
                    + e.getMessage());
        }
    }

    private void searchAvailability() {

        try {

            List<ParkingAvailability> slots =
                    controller.searchAvailability(
                            searchField.getText(),
                            currentUser);

            displayAvailability(slots);

        } catch (SQLException | IllegalArgumentException e) {

            showError("Search failed:\n" + e.getMessage());
        }
    }

    private void displayAvailability(
            List<ParkingAvailability> slots) {

        tableModel.setRowCount(0);

        int availableCount = 0;
        int occupiedCount = 0;

        for (ParkingAvailability slot : slots) {

            String status = slot.getSlotStatus();

            if ("AVAILABLE".equalsIgnoreCase(status)) {
                availableCount++;
            } else if ("OCCUPIED".equalsIgnoreCase(status)) {
                occupiedCount++;
            }

            Object[] row = {
                slot.getSlotId(),
                slot.getAreaName(),
                slot.getSlotCode(),
                slot.getSlotType(),
                status
            };

            tableModel.addRow(row);
        }

        totalLabel.setText("Total Slots: " + slots.size());
        availableLabel.setText("Available: " + availableCount);
        occupiedLabel.setText("Occupied: " + occupiedCount);
    }

    private void showError(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "Parking Availability",
                JOptionPane.ERROR_MESSAGE);
    }
}
