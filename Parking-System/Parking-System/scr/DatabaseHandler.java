import java.sql.*;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHandler {
    private Connection connection;
    private static final int PARKING_CAPACITY = 100;
    private static final double HOURLY_RATE = 2.0;

    public DatabaseHandler() throws SQLException {
        String url = "jdbc:mysql://localhost:3306/parking_system";
        String user = "root";
        String password = "nayan@041";

        connection = DriverManager.getConnection(url, user, password);
        initializeDatabase();
    }

    private void initializeDatabase() throws SQLException {
        String createTableSQL = "CREATE TABLE IF NOT EXISTS parked_vehicles ("
                + "id INT AUTO_INCREMENT PRIMARY KEY,"
                + "license_plate VARCHAR(20) NOT NULL,"
                + "entry_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,"
                + "vehicle_type ENUM('CAR', 'MOTORCYCLE', 'TRUCK') NOT NULL,"
                + "parking_spot INT NOT NULL"
                + ")";
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(createTableSQL);
        }
    }

    public void parkVehicle(String licensePlate, String vehicleType) throws SQLException {
        if (getTotalParkedVehicles() >= PARKING_CAPACITY) {
            throw new SQLException("Parking lot is full");
        }

        int spot = findAvailableSpot();
        if (spot == -1) {
            throw new SQLException("No available parking spots");
        }

        String sql = "INSERT INTO parked_vehicles (license_plate, vehicle_type, parking_spot) VALUES (?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, licensePlate);
            pstmt.setString(2, vehicleType);
            pstmt.setInt(3, spot);
            pstmt.executeUpdate();
        }
    }

    public double removeVehicle(String licensePlate) throws SQLException {
        String sql = "SELECT entry_time, vehicle_type FROM parked_vehicles WHERE license_plate = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, licensePlate);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Timestamp entryTime = rs.getTimestamp("entry_time");
                    String vehicleType = rs.getString("vehicle_type");
                    LocalDateTime now = LocalDateTime.now();
                    long hours = ChronoUnit.HOURS.between(entryTime.toLocalDateTime(), now);
                    double fee = calculateParkingFee(hours, vehicleType);

                    sql = "DELETE FROM parked_vehicles WHERE license_plate = ?";
                    try (PreparedStatement deleteStmt = connection.prepareStatement(sql)) {
                        deleteStmt.setString(1, licensePlate);
                        deleteStmt.executeUpdate();
                    }

                    return fee;
                }
            }
        }
        return -1; // Vehicle not found
    }

    private double calculateParkingFee(long hours, String vehicleType) {
        double rate = HOURLY_RATE;
        switch (vehicleType) {
            case "MOTORCYCLE":
                rate *= 0.5;
                break;
            case "TRUCK":
                rate *= 1.5;
                break;
        }
        return Math.max(rate, hours * rate); // Minimum 1 hour charge
    }

    private int findAvailableSpot() throws SQLException {
        boolean[] spots = new boolean[PARKING_CAPACITY];
        String sql = "SELECT parking_spot FROM parked_vehicles";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                spots[rs.getInt("parking_spot") - 1] = true;
            }
        }
        for (int i = 0; i < PARKING_CAPACITY; i++) {
            if (!spots[i]) {
                return i + 1;
            }
        }
        return -1;
    }

    public List<String> getParkedVehicles() throws SQLException {
        List<String> parkedVehicles = new ArrayList<>();
        String sql = "SELECT license_plate, vehicle_type, parking_spot, entry_time FROM parked_vehicles";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String vehicleInfo = String.format("License: %s, Type: %s, Spot: %d, Entry Time: %s",
                        rs.getString("license_plate"),
                        rs.getString("vehicle_type"),
                        rs.getInt("parking_spot"),
                        rs.getTimestamp("entry_time"));
                parkedVehicles.add(vehicleInfo);
            }
        }
        return parkedVehicles;
    }

    public int getTotalParkedVehicles() throws SQLException {
        String sql = "SELECT COUNT(*) AS total FROM parked_vehicles";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt("total");
            }
        }
        return 0;
    }

    public boolean[][] getParkingMap() throws SQLException {
        boolean[][] map = new boolean[10][10]; // Assuming 10x10 parking lot
        String sql = "SELECT parking_spot FROM parked_vehicles";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                int spot = rs.getInt("parking_spot") - 1;
                map[spot / 10][spot % 10] = true;
            }
        }
        return map;
    }

    public void close() {
        try {
            if (connection != null) {
                connection.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}