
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
import javax.swing.table.DefaultTableModel;

import com.utem.parking.controller.VehicleController;
import com.utem.parking.model.User;
import com.utem.parking.model.Vehicle;

public class VehicleManagementFrame extends JFrame {

    private final User user;
    private final VehicleController controller;

    private JTable vehicleTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    public VehicleManagementFrame(User user) {

        this.user = user;
        this.controller = new VehicleController();

        setTitle("UTeM Smart Parking - Vehicle Management");
        setSize(1100, 650);
        setMinimumSize(new Dimension(900, 550));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(new Color(245, 247, 250));
        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(25, 25, 25, 25));

        // Header
        JLabel titleLabel = new JLabel("Vehicle Management");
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
                "Vehicle ID", "User ID", "Plate Number",
                "Vehicle Type", "Brand", "Color"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        vehicleTable = new JTable(tableModel);
        vehicleTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        vehicleTable.setRowHeight(28);
        vehicleTable.getTableHeader().setFont(
                new Font("SansSerif", Font.BOLD, 13));

        JScrollPane tableScrollPane = new JScrollPane(vehicleTable);

        // Action buttons
        JButton addButton = new JButton("ADD NEW VEHICLE");
        JButton editButton = new JButton("EDIT SELECTED");
        JButton deleteButton = new JButton("SOFT DELETE");
        JButton closeButton = new JButton("CLOSE");

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actionPanel.setBackground(new Color(245, 247, 250));

        actionPanel.add(addButton);
        actionPanel.add(editButton);
        actionPanel.add(deleteButton);
        actionPanel.add(closeButton);

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBackground(new Color(245, 247, 250));
        centerPanel.add(searchPanel, BorderLayout.NORTH);
        centerPanel.add(tableScrollPane, BorderLayout.CENTER);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(actionPanel, BorderLayout.SOUTH);

        add(mainPanel);

        // Button actions
        searchButton.addActionListener(e -> searchVehicles());
        searchField.addActionListener(e -> searchVehicles());
        refreshButton.addActionListener(e -> loadVehicles());
        addButton.addActionListener(e -> addVehicle());
        editButton.addActionListener(e -> editVehicle());
        deleteButton.addActionListener(e -> deleteVehicle());
        closeButton.addActionListener(e -> dispose());

        loadVehicles();
    }

    private void loadVehicles() {

        try {
            displayVehicles(controller.getAllVehicles());
        } catch (SQLException ex) {
            showDatabaseError(ex);
        }
    }

    private void searchVehicles() {

        String keyword = searchField.getText().trim();

        try {
            if (keyword.isEmpty()) {
                loadVehicles();
            } else {
                displayVehicles(controller.searchVehicles(keyword));
            }
        } catch (SQLException ex) {
            showDatabaseError(ex);
        }
    }

    private void displayVehicles(List<Vehicle> vehicles) {

        tableModel.setRowCount(0);

        for (Vehicle vehicle : vehicles) {

            Object[] row = {
                    vehicle.getVehicleId(),
                    vehicle.getUserId(),
                    vehicle.getPlateNumber(),
                    vehicle.getVehicleType(),
                    vehicle.getVehicleBrand(),
                    vehicle.getVehicleColor()
            };

            tableModel.addRow(row);
        }
    }

    private void addVehicle() {

        Vehicle vehicle = showVehicleDialog(null);

        if (vehicle == null) {
            return;
        }

        try {
            controller.addVehicle(vehicle);

            JOptionPane.showMessageDialog(
                    this,
                    "Vehicle added successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );

            loadVehicles();

        } catch (SQLException ex) {
            showDatabaseError(ex);
        }
    }

    private void editVehicle() {

        int selectedRow = vehicleTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a vehicle to edit.",
                    "No Vehicle Selected",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int row = vehicleTable.convertRowIndexToModel(selectedRow);

        Vehicle existing = new Vehicle();

        existing.setVehicleId((int) tableModel.getValueAt(row, 0));
        existing.setUserId((int) tableModel.getValueAt(row, 1));
        existing.setPlateNumber((String) tableModel.getValueAt(row, 2));
        existing.setVehicleType((String) tableModel.getValueAt(row, 3));
        existing.setVehicleBrand((String) tableModel.getValueAt(row, 4));
        existing.setVehicleColor((String) tableModel.getValueAt(row, 5));

        Vehicle updated = showVehicleDialog(existing);

        if (updated == null) {
            return;
        }

        try {
            controller.updateVehicle(updated);

            JOptionPane.showMessageDialog(
                    this,
                    "Vehicle updated successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );

            loadVehicles();

        } catch (SQLException ex) {
            showDatabaseError(ex);
        }
    }

    private void deleteVehicle() {

        int selectedRow = vehicleTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a vehicle to delete.",
                    "No Vehicle Selected",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int row = vehicleTable.convertRowIndexToModel(selectedRow);

        int vehicleId = (int) tableModel.getValueAt(row, 0);
        String plateNumber = (String) tableModel.getValueAt(row, 2);

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to soft delete vehicle "
                + plateNumber + "?",
                "Confirm Soft Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            controller.deleteVehicle(vehicleId);

            JOptionPane.showMessageDialog(
                    this,
                    "Vehicle soft deleted successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );

            loadVehicles();

        } catch (SQLException ex) {
            showDatabaseError(ex);
        }
    }

    private Vehicle showVehicleDialog(Vehicle existing) {

        boolean isEdit = existing != null;

        JTextField userIdField = new JTextField(
                isEdit ? String.valueOf(existing.getUserId()) : "");

        JTextField plateField = new JTextField(
                isEdit ? existing.getPlateNumber() : "");

        String[] vehicleTypes = {
                "CAR", "MOTORCYCLE", "VAN", "OTHER"
        };

        JComboBox<String> typeBox =
                new JComboBox<>(vehicleTypes);

        JTextField brandField = new JTextField(
                isEdit && existing.getVehicleBrand() != null
                        ? existing.getVehicleBrand() : "");

        JTextField colorField = new JTextField(
                isEdit && existing.getVehicleColor() != null
                        ? existing.getVehicleColor() : "");

        if (isEdit) {
            typeBox.setSelectedItem(existing.getVehicleType());
        }

        JPanel formPanel = new JPanel(
                new java.awt.GridLayout(0, 2, 10, 10));

        formPanel.add(new JLabel("Owner User ID:"));
        formPanel.add(userIdField);

        formPanel.add(new JLabel("Plate Number:"));
        formPanel.add(plateField);

        formPanel.add(new JLabel("Vehicle Type:"));
        formPanel.add(typeBox);

        formPanel.add(new JLabel("Brand:"));
        formPanel.add(brandField);

        formPanel.add(new JLabel("Color:"));
        formPanel.add(colorField);

        int result = JOptionPane.showConfirmDialog(
                this,
                formPanel,
                isEdit ? "Edit Vehicle" : "Add New Vehicle",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return null;
        }

        String userIdText = userIdField.getText().trim();
        String plate = plateField.getText().trim();
        String brand = brandField.getText().trim();
        String color = colorField.getText().trim();

        if (userIdText.isEmpty() || plate.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Owner User ID and Plate Number are required.",
                    "Validation Error",
                    JOptionPane.WARNING_MESSAGE
            );
            return null;
        }

        int ownerId;

        try {
            ownerId = Integer.parseInt(userIdText);

            if (ownerId <= 0) {
                throw new NumberFormatException();
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Owner User ID must be a positive number.",
                    "Invalid User ID",
                    JOptionPane.WARNING_MESSAGE
            );
            return null;
        }

        Vehicle vehicle = new Vehicle();

        if (isEdit) {
            vehicle.setVehicleId(existing.getVehicleId());
        }

        vehicle.setUserId(ownerId);
        vehicle.setPlateNumber(plate.toUpperCase());
        vehicle.setVehicleType((String) typeBox.getSelectedItem());
        vehicle.setVehicleBrand(brand);
        vehicle.setVehicleColor(color);
        vehicle.setDeleted(false);

        return vehicle;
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
