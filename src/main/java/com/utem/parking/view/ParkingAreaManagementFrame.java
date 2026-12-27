
package com.utem.parking.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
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
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

import com.utem.parking.controller.ParkingAreaController;
import com.utem.parking.model.ParkingArea;
import com.utem.parking.model.User;

public class ParkingAreaManagementFrame extends JFrame {

    private final User user;
    private final ParkingAreaController controller;

    private JTable areaTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    public ParkingAreaManagementFrame(User user) {

        this.user = user;
        this.controller = new ParkingAreaController();

        setTitle("UTeM Smart Parking - Parking Area Management");
        setSize(1050, 650);
        setMinimumSize(new Dimension(850, 550));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(new Color(245, 247, 250));
        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(25, 25, 25, 25));

        // Header
        JLabel titleLabel = new JLabel("Parking Area Management");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 25));
        titleLabel.setForeground(new Color(20, 45, 85));

        JLabel userLabel = new JLabel(
                "Logged in as: " + user.getFullName()
                + " (" + user.getRole() + ")");

        userLabel.setForeground(Color.GRAY);

        JPanel headerPanel = new JPanel(new BorderLayout(5, 5));
        headerPanel.setBackground(new Color(245, 247, 250));
        headerPanel.add(titleLabel, BorderLayout.NORTH);
        headerPanel.add(userLabel, BorderLayout.SOUTH);

        // Search
        searchField = new JTextField(25);
        searchField.setPreferredSize(new Dimension(250, 35));

        JButton searchButton = new JButton("SEARCH");
        JButton refreshButton = new JButton("REFRESH");

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setBackground(new Color(245, 247, 250));

        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(refreshButton);

        // Table
        String[] columns = {
                "Area ID", "Area Name",
                "Location Description", "User Category"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        areaTable = new JTable(tableModel);
        areaTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        areaTable.setRowHeight(28);
        areaTable.getTableHeader().setFont(
                new Font("SansSerif", Font.BOLD, 13));

        JScrollPane tableScrollPane = new JScrollPane(areaTable);

        // Action buttons
        JButton addButton = new JButton("ADD NEW AREA");
        JButton editButton = new JButton("EDIT SELECTED AREA");
        JButton deleteButton = new JButton("SOFT DELETE");
        JButton closeButton = new JButton("CLOSE");

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actionPanel.setBackground(new Color(245, 247, 250));

        actionPanel.add(addButton);
        actionPanel.add(editButton);
        actionPanel.add(deleteButton);
        actionPanel.add(closeButton);

        // Layout
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBackground(new Color(245, 247, 250));
        centerPanel.add(searchPanel, BorderLayout.NORTH);
        centerPanel.add(tableScrollPane, BorderLayout.CENTER);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(actionPanel, BorderLayout.SOUTH);

        add(mainPanel);

        // Actions
        searchButton.addActionListener(e -> searchAreas());
        searchField.addActionListener(e -> searchAreas());
        refreshButton.addActionListener(e -> loadAreas());
        addButton.addActionListener(e -> addArea());
        editButton.addActionListener(e -> editArea());
        deleteButton.addActionListener(e -> deleteArea());
        closeButton.addActionListener(e -> dispose());

        loadAreas();
    }

    private void loadAreas() {

        try {
            displayAreas(controller.getAllAreas());
        } catch (SQLException ex) {
            showDatabaseError(ex);
        }
    }

    private void searchAreas() {

        String keyword = searchField.getText().trim();

        try {
            if (keyword.isEmpty()) {
                loadAreas();
            } else {
                displayAreas(controller.searchAreas(keyword));
            }
        } catch (SQLException ex) {
            showDatabaseError(ex);
        }
    }

    private void displayAreas(List<ParkingArea> areas) {

        tableModel.setRowCount(0);

        for (ParkingArea area : areas) {

            Object[] row = {
                    area.getAreaId(),
                    area.getAreaName(),
                    area.getLocationDescription(),
                    area.getUserCategory()
            };

            tableModel.addRow(row);
        }
    }

    private void addArea() {

        ParkingArea area = showAreaDialog(null);

        if (area == null) {
            return;
        }

        try {
            controller.addArea(area);

            JOptionPane.showMessageDialog(
                    this,
                    "Parking area added successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );

            loadAreas();

        } catch (SQLException ex) {
            showDatabaseError(ex);
        }
    }

    private void editArea() {

        int selectedRow = areaTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a parking area to edit.",
                    "No Area Selected",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int row = areaTable.convertRowIndexToModel(selectedRow);

        ParkingArea existing = new ParkingArea();

        existing.setAreaId((int) tableModel.getValueAt(row, 0));
        existing.setAreaName((String) tableModel.getValueAt(row, 1));
        existing.setLocationDescription(
                (String) tableModel.getValueAt(row, 2));
        existing.setUserCategory(
                (String) tableModel.getValueAt(row, 3));

        ParkingArea updated = showAreaDialog(existing);

        if (updated == null) {
            return;
        }

        try {
            controller.updateArea(updated);

            JOptionPane.showMessageDialog(
                    this,
                    "Parking area updated successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );

            loadAreas();

        } catch (SQLException ex) {
            showDatabaseError(ex);
        }
    }

    private void deleteArea() {

        int selectedRow = areaTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a parking area to delete.",
                    "No Area Selected",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int row = areaTable.convertRowIndexToModel(selectedRow);

        int areaId = (int) tableModel.getValueAt(row, 0);
        String areaName = (String) tableModel.getValueAt(row, 1);

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to soft delete "
                + areaName + "?\n"
                + "Make sure the area has no active parking slots.",
                "Confirm Soft Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            controller.deleteArea(areaId);

            JOptionPane.showMessageDialog(
                    this,
                    "Parking area soft deleted successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );

            loadAreas();

        } catch (SQLException ex) {
            showDatabaseError(ex);
        }
    }

    private ParkingArea showAreaDialog(ParkingArea existing) {

        boolean isEdit = existing != null;

        JTextField nameField = new JTextField(
                isEdit ? existing.getAreaName() : "");

        JTextField locationField = new JTextField(
                isEdit ? existing.getLocationDescription() : "");

        String[] categories = {"ALL", "STUDENT", "STAFF"};

        JComboBox<String> categoryBox =
                new JComboBox<>(categories);

        if (isEdit) {
            categoryBox.setSelectedItem(existing.getUserCategory());
        }

        JPanel formPanel = new JPanel(
                new java.awt.GridLayout(0, 2, 10, 10));

        formPanel.add(new JLabel("Area Name:"));
        formPanel.add(nameField);

        formPanel.add(new JLabel("Location Description:"));
        formPanel.add(locationField);

        formPanel.add(new JLabel("User Category:"));
        formPanel.add(categoryBox);

        int result = JOptionPane.showConfirmDialog(
                this,
                formPanel,
                isEdit ? "Edit Parking Area" : "Add New Parking Area",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return null;
        }

        String name = nameField.getText().trim();
        String location = locationField.getText().trim();

        if (name.isEmpty() || location.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please complete all required fields.",
                    "Validation Error",
                    JOptionPane.WARNING_MESSAGE
            );
            return null;
        }

        ParkingArea area = new ParkingArea();

        if (isEdit) {
            area.setAreaId(existing.getAreaId());
        }

        area.setAreaName(name);
        area.setLocationDescription(location);
        area.setUserCategory((String) categoryBox.getSelectedItem());
        area.setDeleted(false);

        return area;
    }

    private void showDatabaseError(SQLException ex) {

        JOptionPane.showMessageDialog(
                this,
                "Database operation failed.\n" + ex.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
