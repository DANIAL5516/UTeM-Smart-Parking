
package com.utem.parking.view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingConstants;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

import com.utem.parking.controller.ReportsAnalyticsController;
import com.utem.parking.model.User;

public class ReportsAnalyticsFrame extends JFrame {

    private final User currentUser;
    private final ReportsAnalyticsController controller;

    private JLabel totalReservationsValue;
    private JLabel totalSessionsValue;
    private JLabel totalAreasValue;

    private JPanel reservationChartPanel;
    private JPanel sessionChartPanel;
    private JPanel areaChartPanel;

    public ReportsAnalyticsFrame(User user) {

        currentUser = user;
        controller = new ReportsAnalyticsController();

        setTitle("UTeM Smart Parking - Reports & Analytics");
        setSize(1100, 700);
        setMinimumSize(new Dimension(850, 550));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        createHeader();
        createSummaryPanel();
        createChartTabs();

        loadReports();

        setVisible(true);
    }

    private void createHeader() {

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBorder(
                BorderFactory.createEmptyBorder(15, 20, 10, 20));

        JLabel titleLabel = new JLabel("REPORTS & ANALYTICS");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 22));

        JButton refreshButton = new JButton("REFRESH REPORTS");
        refreshButton.addActionListener(e -> loadReports());

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(refreshButton, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);
    }

    private void createSummaryPanel() {

        JPanel summaryPanel = new JPanel(
                new GridLayout(1, 3, 15, 15));

        summaryPanel.setBorder(
                BorderFactory.createEmptyBorder(10, 20, 10, 20));

        totalReservationsValue = new JLabel("0",
                SwingConstants.CENTER);

        totalSessionsValue = new JLabel("0",
                SwingConstants.CENTER);

        totalAreasValue = new JLabel("0",
                SwingConstants.CENTER);

        summaryPanel.add(createSummaryCard(
                "TOTAL RESERVATIONS",
                totalReservationsValue));

        summaryPanel.add(createSummaryCard(
                "TOTAL PARKING SESSIONS",
                totalSessionsValue));

        summaryPanel.add(createSummaryCard(
                "ACTIVE PARKING AREAS",
                totalAreasValue));

        JPanel container = new JPanel(new BorderLayout());
        container.add(summaryPanel, BorderLayout.CENTER);

        add(container, BorderLayout.BEFORE_FIRST_LINE);
    }

    private JPanel createSummaryCard(
            String title,
            JLabel valueLabel) {

        JPanel card = new JPanel(new BorderLayout(5, 10));

        card.setBackground(java.awt.Color.WHITE);

        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new java.awt.Color(210, 215, 225)),
                BorderFactory.createEmptyBorder(15, 10, 15, 10)));

        JLabel titleLabel = new JLabel(
                title, SwingConstants.CENTER);

        titleLabel.setFont(
                new Font("SansSerif", Font.BOLD, 12));

        valueLabel.setFont(
                new Font("SansSerif", Font.BOLD, 28));

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    private void createChartTabs() {

        JTabbedPane tabbedPane = new JTabbedPane();

        reservationChartPanel = new JPanel(new BorderLayout());
        sessionChartPanel = new JPanel(new BorderLayout());
        areaChartPanel = new JPanel(new BorderLayout());

        tabbedPane.addTab(
                "Reservation Report", reservationChartPanel);

        tabbedPane.addTab(
                "Parking Session Report", sessionChartPanel);

        tabbedPane.addTab(
                "Parking Area Report", areaChartPanel);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));

        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(0, 20, 20, 20));

        mainPanel.add(tabbedPane, BorderLayout.CENTER);

        add(mainPanel, BorderLayout.CENTER);
    }

    private void loadReports() {

        try {

            int totalReservations =
                    controller.getTotalReservations(currentUser);

            int totalSessions =
                    controller.getTotalSessions(currentUser);

            int totalAreas =
                    controller.getTotalParkingAreas(currentUser);

            totalReservationsValue.setText(
                    String.valueOf(totalReservations));

            totalSessionsValue.setText(
                    String.valueOf(totalSessions));

            totalAreasValue.setText(
                    String.valueOf(totalAreas));

            Map<String, Integer> reservationData =
                    controller.getReservationReport(currentUser);

            Map<String, Integer> sessionData =
                    controller.getParkingSessionReport(currentUser);

            Map<String, Integer> areaData =
                    controller.getParkingAreaReport(currentUser);

            displayReservationChart(reservationData);
            displaySessionChart(sessionData);
            displayAreaChart(areaData);

        } catch (SecurityException e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Access Denied",
                    JOptionPane.ERROR_MESSAGE);

            dispose();

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load reports:\n" + e.getMessage(),
                    "Report Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void displayReservationChart(
            Map<String, Integer> data) {

        DefaultPieDataset<String> dataset =
                new DefaultPieDataset<>();

        for (Map.Entry<String, Integer> entry : data.entrySet()) {
            dataset.setValue(entry.getKey(), entry.getValue());
        }

        JFreeChart chart = ChartFactory.createPieChart(
                "Reservations by Status",
                dataset,
                true,
                true,
                false);

        updateChartPanel(reservationChartPanel, chart);
    }

    private void displaySessionChart(
            Map<String, Integer> data) {

        DefaultPieDataset<String> dataset =
                new DefaultPieDataset<>();

        for (Map.Entry<String, Integer> entry : data.entrySet()) {
            dataset.setValue(entry.getKey(), entry.getValue());
        }

        JFreeChart chart = ChartFactory.createPieChart(
                "Parking Sessions by Status",
                dataset,
                true,
                true,
                false);

        updateChartPanel(sessionChartPanel, chart);
    }

    private void displayAreaChart(
            Map<String, Integer> data) {

        DefaultCategoryDataset dataset =
                new DefaultCategoryDataset();

        for (Map.Entry<String, Integer> entry : data.entrySet()) {

            dataset.addValue(
                    entry.getValue(),
                    "Reservations",
                    entry.getKey());
        }

        JFreeChart chart = ChartFactory.createBarChart(
                "Reservations by Parking Area",
                "Parking Area",
                "Number of Reservations",
                dataset);

        updateChartPanel(areaChartPanel, chart);
    }

    private void updateChartPanel(
            JPanel targetPanel,
            JFreeChart chart) {

        targetPanel.removeAll();

        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setMouseWheelEnabled(true);

        targetPanel.add(chartPanel, BorderLayout.CENTER);

        targetPanel.revalidate();
        targetPanel.repaint();
    }
}
