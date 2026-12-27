
package com.utem.parking.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.image.BufferedImage;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListCellRenderer;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

import com.utem.parking.controller.ReservationController;
import com.utem.parking.dao.ParkingSlotDAO;
import com.utem.parking.dao.VehicleDAO;
import com.utem.parking.model.ParkingSlot;
import com.utem.parking.model.Reservation;
import com.utem.parking.model.User;
import com.utem.parking.model.Vehicle;
import com.utem.parking.util.QRCodeUtil;

public class ReservationManagementFrame extends JFrame {

    private final User user;

    private final ReservationController reservationController;
    private final VehicleDAO vehicleDAO;
    private final ParkingSlotDAO parkingSlotDAO;

    private JComboBox<Vehicle> vehicleCombo;
    private JComboBox<ParkingSlot> slotCombo;

    private JTextField startDateField;
    private JTextField startTimeField;
    private JTextField endDateField;
    private JTextField endTimeField;

    private JTextField searchField;

    private JTable reservationTable;
    private DefaultTableModel tableModel;

    private JButton createButton;
    private JButton cancelButton;

    private JButton viewQRButton;

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private static final DateTimeFormatter TIME_FORMATTER =
            DateTimeFormatter.ofPattern("HH.mm");

    private static final DateTimeFormatter DISPLAY_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH.mm");

    // Constructor
    public ReservationManagementFrame(User user) {

        this.user = user;

        reservationController = new ReservationController();
        vehicleDAO = new VehicleDAO();
        parkingSlotDAO = new ParkingSlotDAO();

        setTitle("UTeM Smart Parking - Reservation Management");
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        createReservationForm();
        createTable();
        createBottomPanel();

        loadReservations();

        if (!isAdmin()) {
            loadVehicles();
            loadParkingSlots();
        }

        updateCreateButtonState();

        setVisible(true);
    }

    // Check whether current user is Admin
    private boolean isAdmin() {

        return "ADMIN".equalsIgnoreCase(user.getRole());
    }

    // Create reservation form and header
    private void createReservationForm() {

        JPanel topPanel = new JPanel(new BorderLayout());

        JLabel title = new JLabel(
                "RESERVATION MANAGEMENT",
                SwingConstants.CENTER
        );

        title.setFont(new java.awt.Font(
                "Arial", java.awt.Font.BOLD, 24
        ));

        title.setBorder(BorderFactory.createEmptyBorder(
                20, 10, 15, 10
        ));

        topPanel.add(title, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(
                new GridLayout(4, 4, 10, 10)
        );

        formPanel.setBorder(BorderFactory.createTitledBorder(
                "Create New Reservation"
        ));

        vehicleCombo = new JComboBox<>();
        slotCombo = new JComboBox<>();

        startDateField = new JTextField();
        startTimeField = new JTextField();
        endDateField = new JTextField();
        endTimeField = new JTextField();

        startDateField.setToolTipText(
                "Format: yyyy-MM-dd (Example: 2027-01-15)"
        );

        startTimeField.setToolTipText(
                "Format: HH.mm (Example: 09.00)"
        );

        endDateField.setToolTipText(
                "Format: yyyy-MM-dd (Example: 2027-01-15)"
        );

        endTimeField.setToolTipText(
                "Format: HH.mm (Example: 11.00)"
        );

        // Row 1
        formPanel.add(new JLabel("Vehicle:"));
        formPanel.add(vehicleCombo);

        formPanel.add(new JLabel("Parking Slot:"));
        formPanel.add(slotCombo);

        // Row 2
        formPanel.add(new JLabel("Start Date:"));
        formPanel.add(startDateField);

        formPanel.add(new JLabel("Start Time:"));
        formPanel.add(startTimeField);

        // Row 3
        formPanel.add(new JLabel("End Date:"));
        formPanel.add(endDateField);

        formPanel.add(new JLabel("End Time:"));
        formPanel.add(endTimeField);

        // Row 4
        createButton = new JButton("Create Reservation");
        createButton.addActionListener(e -> createReservation());

        JButton clearButton = new JButton("Clear Form");
        clearButton.addActionListener(e -> clearForm());

        formPanel.add(createButton);
        formPanel.add(clearButton);
        formPanel.add(new JLabel(""));
        formPanel.add(new JLabel(""));

        JPanel formContainer = new JPanel(new BorderLayout());

        formContainer.setBorder(BorderFactory.createEmptyBorder(
                0, 15, 10, 15
        ));

        formContainer.add(formPanel, BorderLayout.CENTER);

        if (isAdmin()) {
            formContainer.setVisible(false);
        }

        topPanel.add(formContainer, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);
    }

    // Create reservation table
    private void createTable() {

        String[] columns = {
                "Reservation ID",
                "User ID",
                "Vehicle ID",
                "Slot ID",
                "Start Time",
                "End Time",
                "Duration (Hours)",
                "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        reservationTable = new JTable(tableModel);

        reservationTable.setRowHeight(25);
        reservationTable.setAutoCreateRowSorter(true);

        JScrollPane scrollPane =
                new JScrollPane(reservationTable);

        JPanel tablePanel = new JPanel(new BorderLayout());

        tablePanel.setBorder(BorderFactory.createTitledBorder(
                "Reservation Records"
        ));

        tablePanel.add(scrollPane, BorderLayout.CENTER);

        JPanel centerPanel = new JPanel(new BorderLayout());

        centerPanel.setBorder(BorderFactory.createEmptyBorder(
                0, 15, 10, 15
        ));

        centerPanel.add(tablePanel, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);
    }

    // Search and action buttons
    private void createBottomPanel() {

        JPanel bottomPanel = new JPanel(
                new BorderLayout(10, 10)
        );

        bottomPanel.setBorder(BorderFactory.createEmptyBorder(
                10, 15, 15, 15
        ));

        JPanel searchPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT)
        );

        searchField = new JTextField(20);

        JButton searchButton = new JButton("Search");
        searchButton.addActionListener(e -> searchReservations());

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadReservations());

        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(refreshButton);

        JPanel actionPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        viewQRButton = new JButton("View QR Code");
        viewQRButton.addActionListener(e -> viewSelectedQRCode());

        cancelButton = new JButton(
                "Cancel Selected Reservation"
        );

        cancelButton.addActionListener(
                e -> cancelSelectedReservation()
        );

        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dispose());

        actionPanel.add(viewQRButton);
        actionPanel.add(cancelButton);
        actionPanel.add(closeButton);

        bottomPanel.add(searchPanel, BorderLayout.WEST);
        bottomPanel.add(actionPanel, BorderLayout.EAST);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    // Load vehicles belonging to logged-in user
    private void loadVehicles() {

        try {

            vehicleCombo.removeAllItems();

            List<Vehicle> vehicles =
                    vehicleDAO.findByUserId(user.getUserId());

            for (Vehicle vehicle : vehicles) {
                vehicleCombo.addItem(vehicle);
            }

            vehicleCombo.setRenderer(createVehicleRenderer());

            if (vehicles.isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "No registered vehicle found. "
                        + "Please register a vehicle first."
                );
            }

        } catch (SQLException ex) {

            showError(
                    "Unable to load vehicles: " + ex.getMessage()
            );
        }

        updateCreateButtonState();
    }

    // Load available parking slots
    private void loadParkingSlots() {

        try {

            slotCombo.removeAllItems();

            List<ParkingSlot> slots =
                    parkingSlotDAO.findAvailable();

            for (ParkingSlot slot : slots) {
                slotCombo.addItem(slot);
            }

            slotCombo.setRenderer(createSlotRenderer());

            if (slots.isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "No available parking slots found."
                );
            }

        } catch (SQLException ex) {

            showError(
                    "Unable to load parking slots: "
                    + ex.getMessage()
            );
        }

        updateCreateButtonState();
    }

    // Update Create Reservation button
    private void updateCreateButtonState() {

        if (createButton == null) {
            return;
        }

        boolean hasVehicle =
                vehicleCombo != null
                && vehicleCombo.getItemCount() > 0;

        boolean hasSlot =
                slotCombo != null
                && slotCombo.getItemCount() > 0;

        createButton.setEnabled(hasVehicle && hasSlot);
    }

    // Vehicle dropdown display
    private ListCellRenderer<Vehicle> createVehicleRenderer() {

        DefaultListCellRenderer renderer =
                new DefaultListCellRenderer();

        return (list, value, index, isSelected, cellHasFocus) -> {

            JLabel label = (JLabel)
                    renderer.getListCellRendererComponent(
                            list, value, index,
                            isSelected, cellHasFocus
                    );

            if (value != null) {

                label.setText(
                        value.getPlateNumber()
                        + " - " + value.getVehicleType()
                );
            }

            return label;
        };
    }

    // Parking slot dropdown display
    private ListCellRenderer<ParkingSlot> createSlotRenderer() {

        DefaultListCellRenderer renderer =
                new DefaultListCellRenderer();

        return (list, value, index, isSelected, cellHasFocus) -> {

            JLabel label = (JLabel)
                    renderer.getListCellRendererComponent(
                            list, value, index,
                            isSelected, cellHasFocus
                    );

            if (value != null) {

                label.setText(
                        value.getSlotCode()
                        + " - " + value.getSlotType()
                );
            }

            return label;
        };
    }

    // Create reservation
    private void createReservation() {

        Vehicle selectedVehicle =
                (Vehicle) vehicleCombo.getSelectedItem();

        ParkingSlot selectedSlot =
                (ParkingSlot) slotCombo.getSelectedItem();

        if (selectedVehicle == null || selectedSlot == null) {

            showError(
                    "Please select a vehicle and parking slot."
            );

            return;
        }

        try {

            // Read date separately
            LocalDate startDate = LocalDate.parse(
                    startDateField.getText().trim(),
                    DATE_FORMATTER
            );

            LocalDate endDate = LocalDate.parse(
                    endDateField.getText().trim(),
                    DATE_FORMATTER
            );

            // Read time separately
            LocalTime startTime = LocalTime.parse(
                    startTimeField.getText().trim(),
                    TIME_FORMATTER
            );

            LocalTime endTime = LocalTime.parse(
                    endTimeField.getText().trim(),
                    TIME_FORMATTER
            );

            // Combine date and time
            LocalDateTime start = startDate.atTime(startTime);
            LocalDateTime end = endDate.atTime(endTime);

            Reservation reservation = new Reservation();

            reservation.setUserId(user.getUserId());

            reservation.setVehicleId(
                    selectedVehicle.getVehicleId()
            );

            reservation.setSlotId(
                    selectedSlot.getSlotId()
            );

            reservation.setStartTime(start);
            reservation.setEndTime(end);

            boolean success =
                    reservationController.createReservation(
                            reservation
                    );

            if (success) {

                JOptionPane.showMessageDialog(
                        this,
                        "Reservation created successfully!\n"
                        + "Reservation ID: "
                        + reservation.getReservationId(),
                        "Reservation Success",
                        JOptionPane.INFORMATION_MESSAGE
                );

                // Display generated QR Code
                showQRCode(reservation.getReservationId());

                clearForm();

                loadReservations();
                loadParkingSlots();
            }

        } catch (DateTimeParseException ex) {

            showError(
                    "Invalid date or time format.\n\n"
                    + "Date format: yyyy-MM-dd\n"
                    + "Example: 2027-01-15\n\n"
                    + "Time format: HH.mm\n"
                    + "Example: 09.00"
            );

        } catch (IllegalArgumentException | SQLException ex) {

            showError(ex.getMessage());
        }
    }

    // Load reservations into table
    private void loadReservations() {

        try {

            List<Reservation> reservations =
                    reservationController.getReservations(user);

            displayReservations(reservations);

        } catch (SQLException ex) {

            showError(
                    "Unable to load reservations: "
                    + ex.getMessage()
            );
        }
    }

    // Search reservations
    private void searchReservations() {

        try {

            List<Reservation> reservations =
                    reservationController.searchReservations(
                            searchField.getText(), user
                    );

            displayReservations(reservations);

        } catch (SQLException ex) {

            showError(
                    "Search failed: " + ex.getMessage()
            );
        }
    }

    // Display reservation records
    private void displayReservations(
            List<Reservation> reservations) {

        tableModel.setRowCount(0);

        for (Reservation reservation : reservations) {

            double duration =
                    reservationController.calculateDurationHours(
                            reservation.getStartTime(),
                            reservation.getEndTime()
                    );

            tableModel.addRow(new Object[] {

                    reservation.getReservationId(),

                    reservation.getUserId(),

                    reservation.getVehicleId(),

                    reservation.getSlotId(),

                    reservation.getStartTime().format(
                            DISPLAY_FORMATTER),

                    reservation.getEndTime().format(
                            DISPLAY_FORMATTER),

                    String.format("%.2f", duration),

                    reservation.getReservationStatus()
            });
        }
    }

    // Generate and display QR Code
    private void showQRCode(int reservationId) {

        try {

            String qrContent =
                    QRCodeUtil.createPayload(reservationId);

            BufferedImage qrImage =
                    QRCodeUtil.generateQRCodeImage(
                            qrContent,
                            300,
                            300
                    );

            JLabel qrLabel = new JLabel(
                    new ImageIcon(qrImage)
            );

            qrLabel.setHorizontalAlignment(
                    SwingConstants.CENTER
            );

            JLabel infoLabel = new JLabel(
                    "Reservation ID: " + reservationId,
                    SwingConstants.CENTER
            );

            infoLabel.setFont(new java.awt.Font(
                    "Arial", java.awt.Font.BOLD, 16
            ));

            JLabel instructionLabel = new JLabel(
                    "Keep this QR Code for parking verification.",
                    SwingConstants.CENTER
            );

            JPanel panel = new JPanel(new BorderLayout(10, 10));

            panel.add(infoLabel, BorderLayout.NORTH);
            panel.add(qrLabel, BorderLayout.CENTER);
            panel.add(instructionLabel, BorderLayout.SOUTH);

            JOptionPane.showMessageDialog(
                    this,
                    panel,
                    "Reservation QR Code",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (Exception ex) {

            showError(
                    "Unable to generate QR Code: "
                    + ex.getMessage()
            );
        }
    }

    // View QR Code for selected reservation
    private void viewSelectedQRCode() {

        int selectedRow = reservationTable.getSelectedRow();

        if (selectedRow == -1) {

            showError(
                    "Please select a reservation first."
            );

            return;
        }

        int modelRow =
                reservationTable.convertRowIndexToModel(
                        selectedRow
                );

        int reservationId = (int) tableModel.getValueAt(
                modelRow, 0
        );

        String status = String.valueOf(
                tableModel.getValueAt(modelRow, 7)
        );

        if ("CANCELLED".equalsIgnoreCase(status)) {

            showError(
                    "This reservation has been cancelled. "
                    + "Its QR Code should not be used."
            );

            return;
        }

        showQRCode(reservationId);
    }

    // Cancel selected reservation
    private void cancelSelectedReservation() {

        int selectedRow = reservationTable.getSelectedRow();

        if (selectedRow == -1) {

            showError(
                    "Please select a reservation first."
            );

            return;
        }

        int modelRow =
                reservationTable.convertRowIndexToModel(
                        selectedRow
                );

        int reservationId = (int) tableModel.getValueAt(
                modelRow, 0
        );

        String status = String.valueOf(
                tableModel.getValueAt(modelRow, 7)
        );

        if (!status.equalsIgnoreCase("PENDING")
                && !status.equalsIgnoreCase("CONFIRMED")) {

            showError(
                    "Only pending or confirmed reservations "
                    + "can be cancelled."
            );

            return;
        }

        int confirmation = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to cancel reservation "
                + reservationId + "?",
                "Confirm Cancellation",
                JOptionPane.YES_NO_OPTION
        );

        if (confirmation != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            boolean success =
                    reservationController.cancelReservation(
                            reservationId, user
                    );

            if (success) {

                JOptionPane.showMessageDialog(
                        this,
                        "Reservation cancelled successfully."
                );

                loadReservations();

            } else {

                showError(
                        "Unable to cancel reservation. "
                        + "It may already be cancelled."
                );
            }

        } catch (SQLException ex) {

            showError(
                    "Cancellation failed: " + ex.getMessage()
            );
        }
    }

    // Clear reservation form
    private void clearForm() {

        startDateField.setText("");
        startTimeField.setText("");
        endDateField.setText("");
        endTimeField.setText("");

        if (vehicleCombo.getItemCount() > 0) {
            vehicleCombo.setSelectedIndex(0);
        }

        if (slotCombo.getItemCount() > 0) {
            slotCombo.setSelectedIndex(0);
        }
    }

    // Display error message
    private void showError(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "Reservation Management",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
