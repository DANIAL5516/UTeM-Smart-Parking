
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
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

import com.utem.parking.controller.ParkingHistoryController;
import com.utem.parking.model.ParkingHistory;
import com.utem.parking.model.User;

public class ParkingHistoryFrame extends JFrame {

    private final User currentUser;
    private final ParkingHistoryController historyController;

    private JTable historyTable;
    private DefaultTableModel tableModel;
    private JLabel recordCountLabel;

    public ParkingHistoryFrame(User currentUser) {

        this.currentUser = currentUser;
        this.historyController = new ParkingHistoryController();

        setTitle("My Parking History");
        setSize(1250, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        createHeader();
        createHistoryTable();
        createButtonPanel();

        loadHistory();

        setVisible(true);
    }

    private void createHeader() {

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBorder(
                BorderFactory.createEmptyBorder(15, 15, 10, 15));

        JLabel titleLabel = new JLabel("My Parking History");
        titleLabel.setFont(
                new Font("Arial", Font.BOLD, 22));

        JLabel descriptionLabel = new JLabel(
                "View your previous parking reservations and sessions.");

        JPanel textPanel = new JPanel(new BorderLayout(5, 5));
        textPanel.add(titleLabel, BorderLayout.NORTH);
        textPanel.add(descriptionLabel, BorderLayout.CENTER);

        recordCountLabel = new JLabel("Records: 0");
        recordCountLabel.setHorizontalAlignment(
                SwingConstants.RIGHT);

        headerPanel.add(textPanel, BorderLayout.CENTER);
        headerPanel.add(recordCountLabel, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);
    }

    private void createHistoryTable() {

        String[] columns = {
            "Reservation ID",
            "Plate Number",
            "Parking Area",
            "Slot Code",
            "Start Time",
            "End Time",
            "Reservation Status",
            "Check-in Time",
            "Check-out Time",
            "Session Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        historyTable = new JTable(tableModel);
        historyTable.setRowHeight(27);
        historyTable.setAutoResizeMode(
                JTable.AUTO_RESIZE_OFF);

        int[] columnWidths = {
            100, 110, 150, 90, 150,
            150, 140, 150, 150, 130
        };

        for (int i = 0; i < columnWidths.length; i++) {
            historyTable.getColumnModel()
                    .getColumn(i)
                    .setPreferredWidth(columnWidths[i]);
        }

        historyTable.setSelectionMode(
                javax.swing.ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(historyTable);

        scrollPane.setBorder(
                BorderFactory.createTitledBorder(
                        "Your Parking Records"));

        add(scrollPane, BorderLayout.CENTER);
    }

    private void createButtonPanel() {

        JPanel buttonPanel = new JPanel();

        JButton refreshButton = new JButton("Refresh");
        JButton closeButton = new JButton("Close");

        refreshButton.addActionListener(e -> loadHistory());
        closeButton.addActionListener(e -> dispose());

        buttonPanel.add(refreshButton);
        buttonPanel.add(closeButton);

        buttonPanel.setBorder(
                BorderFactory.createEmptyBorder(5, 10, 10, 10));

        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void loadHistory() {

        try {

            List<ParkingHistory> historyList =
                    historyController.getMyParkingHistory(currentUser);

            displayHistory(historyList);

        } catch (SQLException | IllegalArgumentException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load parking history:\n" + e.getMessage(),
                    "Parking History Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void displayHistory(List<ParkingHistory> historyList) {

        tableModel.setRowCount(0);

        for (ParkingHistory history : historyList) {

            Object[] row = {
                history.getReservationId(),
                displayValue(history.getPlateNumber()),
                displayValue(history.getAreaName()),
                displayValue(history.getSlotCode()),
                displayValue(history.getStartTime()),
                displayValue(history.getEndTime()),
                displayValue(history.getReservationStatus()),
                displayValue(history.getCheckInTime()),
                displayValue(history.getCheckOutTime()),
                displayValue(history.getSessionStatus())
            };

            tableModel.addRow(row);
        }

        recordCountLabel.setText(
                "Records: " + historyList.size());

        if (historyList.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "You do not have any parking history yet.",
                    "My Parking History",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private String displayValue(String value) {

        return value == null || value.trim().isEmpty()
                ? "-"
                : value;
    }
}
