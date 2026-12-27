
package com.utem.parking.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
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

import com.utem.parking.controller.ParkingAreaController;
import com.utem.parking.controller.ParkingRecommendationController;
import com.utem.parking.model.ParkingArea;
import com.utem.parking.model.ParkingSlot;
import com.utem.parking.model.User;

public class ParkingRecommendationFrame extends JFrame {

    private final User currentUser;

    private final ParkingAreaController areaController;
    private final ParkingRecommendationController recommendationController;

    private JComboBox<ParkingArea> areaComboBox;
    private JTextField slotTypeField;
    private JTextField startDateField;
    private JTextField startTimeField;
    private JTextField endDateField;
    private JTextField endTimeField;

    private JTable recommendationTable;
    private DefaultTableModel tableModel;

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("HH.mm");

    public ParkingRecommendationFrame(User currentUser) {

        this.currentUser = currentUser;

        areaController = new ParkingAreaController();
        recommendationController =
                new ParkingRecommendationController();

        setTitle("Intelligent Parking Recommendation");
        setSize(950, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        createRecommendationForm();
        createRecommendationTable();

        loadParkingAreas();

        setVisible(true);
    }

    private void createRecommendationForm() {

        JPanel formPanel = new JPanel(new GridLayout(5, 4, 10, 10));
        formPanel.setBorder(BorderFactory.createTitledBorder(
                "Find Your Recommended Parking"));

        areaComboBox = new JComboBox<>();

        slotTypeField = new JTextField();

        LocalDateTime defaultStart =
                LocalDateTime.now().plusHours(1);

        LocalDateTime defaultEnd =
                defaultStart.plusHours(2);

        startDateField = new JTextField(
                defaultStart.toLocalDate().format(DATE_FORMAT));

        startTimeField = new JTextField(
                defaultStart.toLocalTime().format(TIME_FORMAT));

        endDateField = new JTextField(
                defaultEnd.toLocalDate().format(DATE_FORMAT));

        endTimeField = new JTextField(
                defaultEnd.toLocalTime().format(TIME_FORMAT));

        formPanel.add(new JLabel("Preferred Parking Area:"));
        formPanel.add(areaComboBox);

        formPanel.add(new JLabel("Preferred Slot Type:"));
        formPanel.add(slotTypeField);

        formPanel.add(new JLabel("Start Date (yyyy-MM-dd):"));
        formPanel.add(startDateField);

        formPanel.add(new JLabel("Start Time (HH.mm):"));
        formPanel.add(startTimeField);

        formPanel.add(new JLabel("End Date (yyyy-MM-dd):"));
        formPanel.add(endDateField);

        formPanel.add(new JLabel("End Time (HH.mm):"));
        formPanel.add(endTimeField);

        JButton findButton = new JButton("Find Smart Parking");
        JButton clearButton = new JButton("Clear Results");

        findButton.addActionListener(e -> findRecommendations());
        clearButton.addActionListener(e -> clearResults());

        formPanel.add(findButton);
        formPanel.add(clearButton);

        formPanel.add(new JLabel("Time format: 24-hour"));
        formPanel.add(new JLabel("Leave slot type blank for any type"));

        add(formPanel, BorderLayout.NORTH);
    }

    private void createRecommendationTable() {

        String[] columns = {
            "Slot ID",
            "Area ID",
            "Slot Code",
            "Slot Type",
            "Score",
            "Recommendation Reason"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        recommendationTable = new JTable(tableModel);
        recommendationTable.setRowHeight(25);

        JScrollPane scrollPane =
                new JScrollPane(recommendationTable);

        scrollPane.setBorder(BorderFactory.createTitledBorder(
                "Recommended Available Parking Slots"));

        add(scrollPane, BorderLayout.CENTER);
    }

    private void loadParkingAreas() {

        try {
            List<ParkingArea> areas = areaController.getAllAreas();

            areaComboBox.removeAllItems();

            String userRole = currentUser.getRole();

            for (ParkingArea area : areas) {

                if (area.isDeleted()) {
                    continue;
                }

                String category = area.getUserCategory();

                if (category == null ||
                        category.equalsIgnoreCase("ALL") ||
                        category.equalsIgnoreCase(userRole)) {

                    areaComboBox.addItem(area);
                }
            }

            if (areaComboBox.getItemCount() == 0) {
                JOptionPane.showMessageDialog(
                        this,
                        "No parking area is available for your account category.",
                        "No Parking Area",
                        JOptionPane.INFORMATION_MESSAGE);
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load parking areas:\n" + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void findRecommendations() {

        try {

            ParkingArea selectedArea =
                    (ParkingArea) areaComboBox.getSelectedItem();

            if (selectedArea == null) {
                JOptionPane.showMessageDialog(
                        this,
                        "Please select a parking area.");
                return;
            }

            LocalDate startDate =
                    LocalDate.parse(startDateField.getText().trim(),
                            DATE_FORMAT);

            LocalTime startTime =
                    LocalTime.parse(startTimeField.getText().trim(),
                            TIME_FORMAT);

            LocalDate endDate =
                    LocalDate.parse(endDateField.getText().trim(),
                            DATE_FORMAT);

            LocalTime endTime =
                    LocalTime.parse(endTimeField.getText().trim(),
                            TIME_FORMAT);

            LocalDateTime startDateTime =
                    LocalDateTime.of(startDate, startTime);

            LocalDateTime endDateTime =
                    LocalDateTime.of(endDate, endTime);

            String preferredSlotType =
                    slotTypeField.getText().trim();

            List<ParkingSlot> recommendations =
                    recommendationController.getRecommendations(
                            currentUser,
                            selectedArea.getAreaId(),
                            preferredSlotType,
                            startDateTime,
                            endDateTime);

            tableModel.setRowCount(0);

            for (ParkingSlot slot : recommendations) {

                int score =
                        recommendationController.calculateScore(
                                slot,
                                selectedArea.getAreaId(),
                                preferredSlotType);

                String reason =
                        recommendationController.getRecommendationReason(
                                slot,
                                selectedArea.getAreaId(),
                                preferredSlotType);

                tableModel.addRow(new Object[] {
                    slot.getSlotId(),
                    slot.getAreaId(),
                    slot.getSlotCode(),
                    slot.getSlotType(),
                    score,
                    reason
                });
            }

            if (recommendations.isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "No suitable parking slots were found for the selected time.",
                        "No Recommendation",
                        JOptionPane.INFORMATION_MESSAGE);

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        recommendations.size()
                        + " parking recommendation(s) found.");
            }

        } catch (java.time.format.DateTimeParseException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Invalid date or time format.\n"
                    + "Date: yyyy-MM-dd\n"
                    + "Time: HH.mm",
                    "Invalid Input",
                    JOptionPane.ERROR_MESSAGE);

        } catch (IllegalArgumentException e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Invalid Input",
                    JOptionPane.WARNING_MESSAGE);

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to find recommendations:\n" + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearResults() {

        tableModel.setRowCount(0);
    }
}
