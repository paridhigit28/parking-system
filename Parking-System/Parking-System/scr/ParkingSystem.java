import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class ParkingSystem {
    private static DatabaseHandler dbHandler;

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            try {
                dbHandler = new DatabaseHandler();
                createAndShowGUI();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null, "Error connecting to database: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        });
    }

    private static void createAndShowGUI() {
        JFrame frame = new JFrame("Enhanced Car Parking System");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(900, 700);
        frame.setLayout(new BorderLayout());

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Dashboard", new DashboardPanel(dbHandler));
        tabbedPane.addTab("Park Vehicle", new ParkVehiclePanel(dbHandler));
        tabbedPane.addTab("Remove Vehicle", new RemoveVehiclePanel(dbHandler));
        tabbedPane.addTab("View Parked Vehicles", new ViewParkedVehiclesPanel(dbHandler));
        tabbedPane.addTab("Parking Map", new ParkingMapPanel(dbHandler));
        tabbedPane.addTab("Reports", new ReportPanel(dbHandler));

        frame.add(tabbedPane, BorderLayout.CENTER);

        JLabel statusBar = new JLabel(" Welcome to Enhanced Car Parking System");
        statusBar.setBorder(BorderFactory.createEtchedBorder());
        frame.add(statusBar, BorderLayout.SOUTH);

        frame.setVisible(true);
    }
}