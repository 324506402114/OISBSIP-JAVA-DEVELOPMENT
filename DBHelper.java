package com.reservation;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * Central place for all database access. Uses SQLite (no server needed —
 * the whole database is a single file, reservation.db, created next to the
 * app on first run). Every query uses PreparedStatement, so user input is
 * always bound as a parameter and never concatenated into SQL — this is
 * what prevents SQL injection.
 */
public class DBHelper {

    private static final String DB_URL = "jdbc:sqlite:reservation.db";

    /** Opens a new connection. Callers are expected to use try-with-resources. */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    /**
     * Creates tables if they don't exist yet and seeds a default login
     * plus a handful of trains so the app is usable immediately.
     */
    public static void initializeDatabase() {
        String users = "CREATE TABLE IF NOT EXISTS users (" +
                "username TEXT PRIMARY KEY," +
                "password TEXT NOT NULL)";

        String trains = "CREATE TABLE IF NOT EXISTS trains (" +
                "train_number TEXT PRIMARY KEY," +
                "train_name TEXT NOT NULL)";

        String reservations = "CREATE TABLE IF NOT EXISTS reservations (" +
                "pnr TEXT PRIMARY KEY," +
                "passenger_name TEXT NOT NULL," +
                "train_number TEXT NOT NULL," +
                "train_name TEXT NOT NULL," +
                "class_type TEXT NOT NULL," +
                "journey_date TEXT NOT NULL," +
                "source_station TEXT NOT NULL," +
                "destination_station TEXT NOT NULL," +
                "booked_at TEXT NOT NULL)";

        try (Connection conn = getConnection(); Statement st = conn.createStatement()) {
            st.execute(users);
            st.execute(trains);
            st.execute(reservations);
            seedDefaultUser(conn);
            seedTrains(conn);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to initialize database: " + e.getMessage(), e);
        }
    }

    private static void seedDefaultUser(Connection conn) throws SQLException {
        String checkSql = "SELECT COUNT(*) FROM users";
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(checkSql)) {
            if (rs.next() && rs.getInt(1) == 0) {
                String insert = "INSERT INTO users(username, password) VALUES (?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(insert)) {
                    ps.setString(1, "admin");
                    ps.setString(2, "admin123");
                    ps.executeUpdate();
                }
            }
        }
    }

    private static void seedTrains(Connection conn) throws SQLException {
        String checkSql = "SELECT COUNT(*) FROM trains";
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(checkSql)) {
            if (rs.next() && rs.getInt(1) == 0) {
                String[][] sample = {
                        {"12345", "Coastal Express"},
                        {"22222", "Highland Rover"},
                        {"30045", "Metro Shuttle"},
                        {"56789", "Valley Superfast"},
                        {"70011", "Riverside Passenger"}
                };
                String insert = "INSERT INTO trains(train_number, train_name) VALUES (?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(insert)) {
                    for (String[] row : sample) {
                        ps.setString(1, row[0]);
                        ps.setString(2, row[1]);
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
            }
        }
    }

    /** Returns true if the username/password pair matches a row in users. */
    public static boolean validateLogin(String username, String password) {
        String sql = "SELECT 1 FROM users WHERE username = ? AND password = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Login check failed: " + e.getMessage(), e);
        }
    }

    /** Looks up the train name for a given train number, or null if not found. */
    public static String getTrainName(String trainNumber) {
        String sql = "SELECT train_name FROM trains WHERE train_number = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, trainNumber);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Train lookup failed: " + e.getMessage(), e);
        }
    }

    /** Returns all train numbers, for populating the combo box. */
    public static java.util.List<String> getAllTrainNumbers() {
        java.util.List<String> list = new java.util.ArrayList<>();
        String sql = "SELECT train_number FROM trains ORDER BY train_number";
        try (Connection conn = getConnection(); Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(rs.getString(1));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load trains: " + e.getMessage(), e);
        }
        return list;
    }

    /** Generates a PNR that is guaranteed not to collide with an existing one. */
    public static String generateUniquePNR() {
        String pnr;
        do {
            // 10-digit numeric PNR, similar in spirit to real railway PNRs
            long candidate = 1000000000L + (long) (Math.random() * 8999999999L);
            pnr = String.valueOf(candidate);
        } while (reservationExists(pnr));
        return pnr;
    }

    private static boolean reservationExists(String pnr) {
        String sql = "SELECT 1 FROM reservations WHERE pnr = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pnr);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("PNR uniqueness check failed: " + e.getMessage(), e);
        }
    }

    /** Persists a new reservation and returns the generated PNR. */
    public static String insertReservation(Reservation r) {
        String pnr = generateUniquePNR();
        String sql = "INSERT INTO reservations(pnr, passenger_name, train_number, train_name, " +
                "class_type, journey_date, source_station, destination_station, booked_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pnr);
            ps.setString(2, r.getPassengerName());
            ps.setString(3, r.getTrainNumber());
            ps.setString(4, r.getTrainName());
            ps.setString(5, r.getClassType());
            ps.setString(6, r.getJourneyDate());
            ps.setString(7, r.getSourceStation());
            ps.setString(8, r.getDestinationStation());
            ps.setString(9, LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to save reservation: " + e.getMessage(), e);
        }
        return pnr;
    }

    /** Fetches a reservation by PNR, or null if it doesn't exist. */
    public static Reservation getReservationByPNR(String pnr) {
        String sql = "SELECT pnr, passenger_name, train_number, train_name, class_type, " +
                "journey_date, source_station, destination_station, booked_at " +
                "FROM reservations WHERE pnr = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pnr);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                Reservation r = new Reservation();
                r.setPnr(rs.getString("pnr"));
                r.setPassengerName(rs.getString("passenger_name"));
                r.setTrainNumber(rs.getString("train_number"));
                r.setTrainName(rs.getString("train_name"));
                r.setClassType(rs.getString("class_type"));
                r.setJourneyDate(rs.getString("journey_date"));
                r.setSourceStation(rs.getString("source_station"));
                r.setDestinationStation(rs.getString("destination_station"));
                r.setBookedAt(rs.getString("booked_at"));
                return r;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch reservation: " + e.getMessage(), e);
        }
    }

    /** Deletes a reservation by PNR. Returns true if a row was actually removed. */
    public static boolean deleteReservation(String pnr) {
        String sql = "DELETE FROM reservations WHERE pnr = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pnr);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to cancel reservation: " + e.getMessage(), e);
        }
    }
}
