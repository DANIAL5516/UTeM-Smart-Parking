
package com.utem.parking.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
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

import com.utem.parking.controller.ActivityLogController;
import com.utem.parking.model.ActivityLog;
import com.utem.parking.model.User;

public class ActivityLogManagementFrame extends JFrame {

    private final User currentUser;

    private final ActivityLogController controller =
            new ActivityLogController();

    private final JTextField searchField =
            new JTextField(20);

    private final DefaultTableModel tableModel =
            new DefaultTableModel(
                    new String[]{
                        "Log ID",
                        "User ID",
                        "Activity Type",
                        "Description",
                        "Date & Time"
                    }, 0) {

                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

    private final JTable logTable = new JTable(tableModel);

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public ActivityLogManagementFrame(User currentUser) {

        this.currentUser = currentUser;

        setTitle("UTeM Smart Parking - Activity Log Management");
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // Combine header and search panel
        JPanel topPanel = new JPanel(new BorderLayout());

        topPanel.add(createHeaderPanel(), BorderLayout.NORTH);
        topPanel.add(createSearchPanel(), BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);

        createTable();
        createFooter();

        loadLogs();

        setVisible(true);
    }

    // Header Panel
    private JPanel createHeaderPanel() {

        JPanel header = new JPanel(new BorderLayout());

        header.setBorder(BorderFactory.createEmptyBorder(
                15, 20, 5, 20));

        JLabel title = new JLabel("Activity Log Management");

        title.setFont(
                title.getFont().deriveFont(Font.BOLD, 22f));

        JLabel subtitle = new JLabel(
                "View and search system activities recorded in the database.");

        JPanel textPanel = new JPanel(
                new BorderLayout(5, 5));

        textPanel.add(title, BorderLayout.NORTH);
        textPanel.add(subtitle, BorderLayout.SOUTH);

        header.add(textPanel, BorderLayout.CENTER);

        return header;
    }

    // Search Panel
    private JPanel createSearchPanel() {

        JPanel searchPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT));

        searchPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        5, 15, 5, 15));

        JButton searchButton = new JButton("Search");
        JButton refreshButton = new JButton("Refresh");

        searchButton.addActionListener(e -> searchLogs());

        refreshButton.addActionListener(e -> {
            searchField.setText("");
            loadLogs();
        });

        searchPanel.add(new JLabel("Search Activity:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(refreshButton);

        return searchPanel;
    }

    // Table
    private void createTable() {

        logTable.setRowHeight(25);

        logTable.setAutoCreateRowSorter(true);

        logTable.setSelectionMode(
                javax.swing.ListSelectionModel.SINGLE_SELECTION);

        logTable.getColumnModel().getColumn(0)
                .setPreferredWidth(70);

        logTable.getColumnModel().getColumn(1)
                .setPreferredWidth(80);

        logTable.getColumnModel().getColumn(2)
                .setPreferredWidth(150);

        logTable.getColumnModel().getColumn(3)
                .setPreferredWidth(420);

        logTable.getColumnModel().getColumn(4)
                .setPreferredWidth(180);

        JScrollPane scrollPane = new JScrollPane(logTable);

        scrollPane.setBorder(
                BorderFactory.createEmptyBorder(
                        0, 15, 5, 15));

        add(scrollPane, BorderLayout.CENTER);
    }

    // Footer
    private void createFooter() {

        JPanel footer = new JPanel(
                new FlowLayout(FlowLayout.RIGHT));

        footer.setBorder(
                BorderFactory.createEmptyBorder(
                        5, 15, 15, 15));

        JButton closeButton = new JButton("Close");

        closeButton.addActionListener(e -> dispose());

        footer.add(closeButton);

        add(footer, BorderLayout.SOUTH);
    }

    // Load All Activity Logs
    private void loadLogs() {

        try {

            List<ActivityLog> logs =
                    controller.getAllLogs(currentUser);

            displayLogs(logs);

        } catch (SQLException | SecurityException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load activity logs:\n"
                            + e.getMessage(),
                    "Activity Log Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // Search Activity Logs
    private void searchLogs() {

        try {

            List<ActivityLog> logs =
                    controller.searchLogs(
                            searchField.getText(),
                            currentUser);

            displayLogs(logs);

        } catch (SQLException | SecurityException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to search activity logs:\n"
                            + e.getMessage(),
                    "Search Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // Display Activity Logs
    private void displayLogs(List<ActivityLog> logs) {

        tableModel.setRowCount(0);

        for (ActivityLog log : logs) {

            String dateTime = log.getCreatedAt() == null
                    ? ""
                    : log.getCreatedAt().format(DATE_FORMAT);

            tableModel.addRow(new Object[]{
                log.getLogId(),

                log.getUserId() == null
                        ? "System"
                        : log.getUserId(),

                log.getActivityType(),

                log.getDescription(),

                dateTime
            });
        }
    }
}
