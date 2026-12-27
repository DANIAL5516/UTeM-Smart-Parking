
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

import com.utem.parking.controller.ParkingSlotController;
import com.utem.parking.model.ParkingSlot;
import com.utem.parking.model.User;

public class ParkingSlotManagementFrame extends JFrame {

    private final User user;
    private final ParkingSlotController controller;

    private JTable slotTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    public ParkingSlotManagementFrame(User user) {

        this.user = user;
        this.controller = new ParkingSlotController();

        setTitle("UTeM Smart Parking - Parking Slot Management");
        setSize(1050, 650);
        setMinimumSize(new Dimension(850, 550));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(new Color(245, 247, 250));
        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(25, 25, 25, 25));

        // Header
        JLabel titleLabel = new JLabel("Parking Slot Management");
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

        // Search panel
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
                "Slot ID", "Area ID", "Slot Code",
                "Slot Type", "Slot Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        slotTable = new JTable(tableModel);
        slotTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        slotTable.setRowHeight(28);
        slotTable.getTableHeader().setFont(
                new Font("SansSerif", Font.BOLD, 13));

        JScrollPane tableScrollPane = new JScrollPane(slotTable);

        // Action buttons
        JButton addButton = new JButton("ADD NEW SLOT");
        JButton editButton = new JButton("EDIT SELECTED SLOT");
        JButton deleteButton = new JButton("SOFT DELETE");
        JButton closeButton = new JButton("CLOSE");

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actionPanel.setBackground(new Color(245, 247, 250));

        actionPanel.add(addButton);
        actionPanel.add(editButton);
        actionPanel.add(deleteButton);
        actionPanel.add(closeButton);

        // Center section
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBackground(new Color(245, 247, 250));
        centerPanel.add(searchPanel, BorderLayout.NORTH);
        centerPanel.add(tableScrollPane, BorderLayout.CENTER);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(actionPanel, BorderLayout.SOUTH);

        add(mainPanel);

        // Button actions
        searchButton.addActionListener(e -> searchSlots());

        searchField.addActionListener(e -> searchSlots());

        refreshButton.addActionListener(e -> loadSlots());

        addButton.addActionListener(e -> addSlot());

        editButton.addActionListener(e -> editSlot());

        deleteButton.addActionListener(e -> deleteSlot());

        closeButton.addActionListener(e -> dispose());

        loadSlots();
    }

    private void loadSlots() {

        try {
            List<ParkingSlot> slots = controller.getAllSlots();
            displaySlots(slots);

        } catch (SQLException ex) {
            showDatabaseError(ex);
        }
    }

    private void searchSlots() {

        String keyword = searchField.getText().trim();

        try {
            List<ParkingSlot> slots;

            if (keyword.isEmpty()) {
                slots = controller.getAllSlots();
            } else {
                slots = controller.searchSlots(keyword);
            }

            displaySlots(slots);

        } catch (SQLException ex) {
            showDatabaseError(ex);
        }
    }

    private void displaySlots(List<ParkingSlot> slots) {

        tableModel.setRowCount(0);

        for (ParkingSlot slot : slots) {

            Object[] row = {
                    slot.getSlotId(),
                    slot.getAreaId(),
                    slot.getSlotCode(),
                    slot.getSlotType(),
                    slot.getSlotStatus()
            };

            tableModel.addRow(row);
        }
    }

    private void addSlot() {

        ParkingSlot slot = showSlotDialog(null);

        if (slot == null) {
            return;
        }

        try {
            controller.addSlot(slot);

            JOptionPane.showMessageDialog(
                    this,
                    "Parking slot added successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );

            loadSlots();

        } catch (SQLException ex) {
            showDatabaseError(ex);
        }
    }

    private void editSlot() {

        int selectedRow = slotTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a parking slot to edit.",
                    "No Slot Selected",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int modelRow = slotTable.convertRowIndexToModel(selectedRow);

        ParkingSlot existingSlot = new ParkingSlot();

        existingSlot.setSlotId(
                (int) tableModel.getValueAt(modelRow, 0));

        existingSlot.setAreaId(
                (int) tableModel.getValueAt(modelRow, 1));

        existingSlot.setSlotCode(
                (String) tableModel.getValueAt(modelRow, 2));

        existingSlot.setSlotType(
                (String) tableModel.getValueAt(modelRow, 3));

        existingSlot.setSlotStatus(
                (String) tableModel.getValueAt(modelRow, 4));

        ParkingSlot updatedSlot = showSlotDialog(existingSlot);

        if (updatedSlot == null) {
            return;
        }

        try {
            controller.updateSlot(updatedSlot);

            JOptionPane.showMessageDialog(
                    this,
                    "Parking slot updated successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );

            loadSlots();

        } catch (SQLException ex) {
            showDatabaseError(ex);
        }
    }

    private void deleteSlot() {

        int selectedRow = slotTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a parking slot to delete.",
                    "No Slot Selected",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int modelRow = slotTable.convertRowIndexToModel(selectedRow);

        int slotId = (int) tableModel.getValueAt(modelRow, 0);
        String slotCode = (String) tableModel.getValueAt(modelRow, 2);

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete slot "
                + slotCode + "?\nThe record will be soft deleted.",
                "Confirm Soft Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            controller.deleteSlot(slotId);

            JOptionPane.showMessageDialog(
                    this,
                    "Parking slot soft deleted successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );

            loadSlots();

        } catch (SQLException ex) {
            showDatabaseError(ex);
        }
    }

    private ParkingSlot showSlotDialog(ParkingSlot existingSlot) {

        boolean isEdit = existingSlot != null;

        JTextField areaIdField = new JTextField(
                isEdit ? String.valueOf(existingSlot.getAreaId()) : "");

        JTextField slotCodeField = new JTextField(
                isEdit ? existingSlot.getSlotCode() : "");

        String[] slotTypes = {
                "NORMAL", "MOTORCYCLE", "DISABLED"
        };

        JComboBox<String> slotTypeBox =
                new JComboBox<>(slotTypes);

        String[] slotStatuses = {
                "AVAILABLE", "OCCUPIED",
                "RESERVED", "MAINTENANCE"
        };

        JComboBox<String> slotStatusBox =
                new JComboBox<>(slotStatuses);

        if (isEdit) {
            slotTypeBox.setSelectedItem(existingSlot.getSlotType());
            slotStatusBox.setSelectedItem(existingSlot.getSlotStatus());
        } else {
            slotStatusBox.setSelectedItem("AVAILABLE");
        }

        JPanel formPanel = new JPanel(
                new java.awt.GridLayout(0, 2, 10, 10));

        formPanel.add(new JLabel("Parking Area ID:"));
        formPanel.add(areaIdField);

        formPanel.add(new JLabel("Slot Code:"));
        formPanel.add(slotCodeField);

        formPanel.add(new JLabel("Slot Type:"));
        formPanel.add(slotTypeBox);

        formPanel.add(new JLabel("Slot Status:"));
        formPanel.add(slotStatusBox);

        int result = JOptionPane.showConfirmDialog(
                this,
                formPanel,
                isEdit ? "Edit Parking Slot" : "Add New Parking Slot",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return null;
        }

        String areaText = areaIdField.getText().trim();
        String slotCode = slotCodeField.getText().trim();

        if (areaText.isEmpty() || slotCode.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please complete all required fields.",
                    "Validation Error",
                    JOptionPane.WARNING_MESSAGE
            );
            return null;
        }

        int areaId;

        try {
            areaId = Integer.parseInt(areaText);

            if (areaId <= 0) {
                throw new NumberFormatException();
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Parking Area ID must be a positive number.",
                    "Invalid Area ID",
                    JOptionPane.WARNING_MESSAGE
            );
            return null;
        }

        ParkingSlot slot = new ParkingSlot();

        if (isEdit) {
            slot.setSlotId(existingSlot.getSlotId());
        }

        slot.setAreaId(areaId);
        slot.setSlotCode(slotCode);
        slot.setSlotType((String) slotTypeBox.getSelectedItem());
        slot.setSlotStatus((String) slotStatusBox.getSelectedItem());
        slot.setDeleted(false);

        return slot;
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
