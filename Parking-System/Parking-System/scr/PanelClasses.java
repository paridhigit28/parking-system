import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

class DashboardPanel extends JPanel {
    private JLabel totalVehiclesLabel;
    private JLabel availableSpotsLabel;
    private DatabaseHandler dbHandler;

    public DashboardPanel(DatabaseHandler dbHandler) {
        this.dbHandler = dbHandler;
        setLayout(new GridBagLayout());
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 0, 10, 0);

        JLabel titleLabel = new JLabel("Parking System Dashboard");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        add(titleLabel, gbc);

        totalVehiclesLabel = new JLabel("Total Vehicles Parked: 0");
        totalVehiclesLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        add(totalVehiclesLabel, gbc);

        availableSpotsLabel = new JLabel("Available Parking Spots: 100");
        availableSpotsLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        add(availableSpotsLabel, gbc);

        JButton refreshButton = new JButton("Refresh Dashboard");
        refreshButton.addActionListener(e -> refreshDashboard());
        add(refreshButton, gbc);

        refreshDashboard();
    }

    private void refreshDashboard() {
        try {
            int totalVehicles = dbHandler.getTotalParkedVehicles();
            totalVehiclesLabel.setText("Total Vehicles Parked: " + totalVehicles);
            availableSpotsLabel.setText("Available Parking Spots: " + (100 - totalVehicles));
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error fetching data: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}

class ParkVehiclePanel extends JPanel {
    private JTextField licensePlateField;
    private JComboBox<String> vehicleTypeComboBox;
    private DatabaseHandler dbHandler;

    public ParkVehiclePanel(DatabaseHandler dbHandler) {
        this.dbHandler = dbHandler;
        setLayout(new GridBagLayout());
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 0, 10, 0);

        JLabel titleLabel = new JLabel("Park a Vehicle");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        add(titleLabel, gbc);

        JLabel licensePlateLabel = new JLabel("Enter the license plate number:");
        add(licensePlateLabel, gbc);

        licensePlateField = new JTextField(15);
        add(licensePlateField, gbc);

        JLabel vehicleTypeLabel = new JLabel("Select vehicle type:");
        add(vehicleTypeLabel, gbc);

        vehicleTypeComboBox = new JComboBox<>(new String[]{"CAR", "MOTORCYCLE", "TRUCK"});
        add(vehicleTypeComboBox, gbc);

        JButton parkButton = new JButton("Park Vehicle");
        parkButton.addActionListener(e -> parkVehicle());
        add(parkButton, gbc);
    }

    private void parkVehicle() {
        String licensePlate = licensePlateField.getText().trim();
        String vehicleType = (String) vehicleTypeComboBox.getSelectedItem();
        if (!licensePlate.isEmpty()) {
            try {
                dbHandler.parkVehicle(licensePlate, vehicleType);
                JOptionPane.showMessageDialog(this, "Vehicle parked successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                licensePlateField.setText("");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error parking vehicle: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please enter a license plate number.", "Input Error", JOptionPane.WARNING_MESSAGE);
        }
    }
}

class RemoveVehiclePanel extends JPanel {
    private JTextField licensePlateField;
    private DatabaseHandler dbHandler;

    public RemoveVehiclePanel(DatabaseHandler dbHandler) {
        this.dbHandler = dbHandler;
        setLayout(new GridBagLayout());
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 0, 10, 0);

        JLabel titleLabel = new JLabel("Remove a Vehicle");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        add(titleLabel, gbc);

        JLabel instructionLabel = new JLabel("Enter the license plate number to remove:");
        add(instructionLabel, gbc);

        licensePlateField = new JTextField(15);
        add(licensePlateField, gbc);

        JButton removeButton = new JButton("Remove Vehicle");
        removeButton.addActionListener(e -> removeVehicle());
        add(removeButton, gbc);
    }

    private void removeVehicle() {
        String licensePlate = licensePlateField.getText().trim();
        if (!licensePlate.isEmpty()) {
            try {
                double fee = dbHandler.removeVehicle(licensePlate);
                if (fee >= 0) {
                    JOptionPane.showMessageDialog(this, String.format("Vehicle removed successfully! Parking fee: $%.2f", fee), "Success", JOptionPane.INFORMATION_MESSAGE);
                    licensePlateField.setText("");
                } else {
                    JOptionPane.showMessageDialog(this, "Vehicle not found in the parking lot.", "Not Found", JOptionPane.WARNING_MESSAGE);
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error removing vehicle: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please enter a license plate number.", "Input Error", JOptionPane.WARNING_MESSAGE);
        }
    }
}

class ViewParkedVehiclesPanel extends JPanel {
    private JTextArea parkedVehiclesArea;
    private DatabaseHandler dbHandler;

    public ViewParkedVehiclesPanel(DatabaseHandler dbHandler) {
        this.dbHandler = dbHandler;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("View Parked Vehicles");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        add(titleLabel, BorderLayout.NORTH);

        parkedVehiclesArea = new JTextArea(20, 40);
        parkedVehiclesArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(parkedVehiclesArea);
        add(scrollPane, BorderLayout.CENTER);

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> refreshParkedVehicles());
        add(refreshButton, BorderLayout.SOUTH);

        refreshParkedVehicles();
    }

    private void refreshParkedVehicles() {
        try {
            List<String> parkedVehicles = dbHandler.getParkedVehicles();
            parkedVehiclesArea.setText("");
            for (String vehicle : parkedVehicles) {
                parkedVehiclesArea.append(vehicle + "\n");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error fetching parked vehicles: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}

class ParkingMapPanel extends JPanel {
    private DatabaseHandler dbHandler;
    private JPanel mapPanel;

    public ParkingMapPanel(DatabaseHandler dbHandler) {
        this.dbHandler = dbHandler;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("Parking Map");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        add(titleLabel, BorderLayout.NORTH);

        mapPanel = new JPanel(new GridLayout(10, 10, 5, 5));
        add(mapPanel, BorderLayout.CENTER);

        JButton refreshButton = new JButton("Refresh Map");
        refreshButton.addActionListener(e -> refreshMap());
        add(refreshButton, BorderLayout.SOUTH);

        refreshMap();
    }

    private void refreshMap() {
        try {
            boolean[][] parkingMap = dbHandler.getParkingMap();
            mapPanel.removeAll();
            for (int i = 0; i < 10; i++) {
                for (int j = 0; j < 10; j++) {
                    JPanel spot = new JPanel();
                    spot.setPreferredSize(new Dimension(30, 30));
                    spot.setBackground(parkingMap[i][j] ? Color.RED : Color.GREEN);
                    spot.setBorder(BorderFactory.createLineBorder(Color.BLACK));
                    mapPanel.add(spot);
                }
            }
            mapPanel.revalidate();
            mapPanel.repaint();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error fetching parking map: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}

class ReportPanel extends JPanel {
    private DatabaseHandler dbHandler;
    private JTextArea reportArea;

    public ReportPanel(DatabaseHandler dbHandler) {
        this.dbHandler = dbHandler;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("Parking System Reports");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        add(titleLabel, BorderLayout.NORTH);

        reportArea = new JTextArea(20, 40);
        reportArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(reportArea);
        add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton occupancyReportButton = new JButton("Occupancy Report");
        occupancyReportButton.addActionListener(e -> generateOccupancyReport());
        buttonPanel.add(occupancyReportButton);

        JButton revenueReportButton = new JButton("Revenue Report");
        revenueReportButton.addActionListener(e -> generateRevenueReport());
        buttonPanel.add(revenueReportButton);

        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void generateOccupancyReport() {
        try {
            int totalParked = dbHandler.getTotalParkedVehicles();
            int totalCapacity = 100; // Assuming total capacity is 100
            double occupancyRate = (double) totalParked / totalCapacity * 100;

            reportArea.setText(String.format("Occupancy Report\n\n" +
                            "Total Parking Capacity: %d\n" +
                            "Currently Parked Vehicles: %d\n" +
                            "Occupancy Rate: %.2f%%\n" +
                            "Available Spots: %d\n",
                    totalCapacity, totalParked, occupancyRate, (totalCapacity - totalParked)));
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error generating occupancy report: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void generateRevenueReport() {
        // This is a placeholder method. In a real system, you would calculate actual revenue.
        reportArea.setText("Revenue Report\n\n" +
                "This feature is not implemented in the current version.\n" +
                "In a full system, this report would show:\n" +
                "- Daily Revenue\n" +
                "- Weekly Revenue\n" +
                "- Monthly Revenue\n" +
                "- Average Revenue per Vehicle\n" +
                "- Revenue by Vehicle Type");
    }
}