package com.example.railway;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.math.BigDecimal;

public class BookingDAO {

    // Passenger Info class
    public static class PassengerInfo {
        public String name;
        public int age;
        public String gender;

        public PassengerInfo(String name, int age, String gender) {
            this.name = name;
            this.age = age;
            this.gender = gender;
        }
    }

    public List<Train> getAllTrains() throws Exception {
        List<Train> trains = new ArrayList<>();
        String sql = "SELECT train_id, train_name, source, destination, seats_available, fare_per_seat FROM trains";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                trains.add(new Train(
                        rs.getInt("train_id"),
                        rs.getString("train_name"),
                        rs.getString("source"),
                        rs.getString("destination"),
                        rs.getInt("seats_available"),
                        rs.getBigDecimal("fare_per_seat")
                ));
            }
        }
        return trains;
    }

    // NEW: Book tickets with passenger details
    public String bookTicketsWithPassengers(int trainId, Date journeyDate, List<PassengerInfo> passengers,
                                            String bookedBy, String transactionId, String paymentMethod, BigDecimal paidAmount) throws Exception {
        String select = "SELECT seats_available, fare_per_seat FROM trains WHERE train_id=? FOR UPDATE";
        String update = "UPDATE trains SET seats_available = seats_available - ? WHERE train_id=?";
        String insertBooking = "INSERT INTO bookings (pnr, passenger_name, train_id, journey_date, seats_booked, total_fare, booked_by, transaction_id, payment_method, payment_amount) VALUES (?,?,?,?,?,?,?,?,?,?)";
        String insertPassenger = "INSERT INTO passengers (booking_id, passenger_name, age, gender) VALUES (?,?,?,?)";

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement psSel = con.prepareStatement(select)) {
                psSel.setInt(1, trainId);
                ResultSet rs = psSel.executeQuery();
                if (!rs.next()) { con.rollback(); return null; }

                int available = rs.getInt("seats_available");
                BigDecimal fare = rs.getBigDecimal("fare_per_seat");
                int seatsToBook = passengers.size();

                if (available < seatsToBook) { con.rollback(); return null; }

                BigDecimal total = fare.multiply(new BigDecimal(seatsToBook));
                String pnr = generateUniquePNR(con);

                // Update train seats
                try (PreparedStatement psUpd = con.prepareStatement(update)) {
                    psUpd.setInt(1, seatsToBook);
                    psUpd.setInt(2, trainId);
                    psUpd.executeUpdate();
                }

                // Insert booking
                int bookingId;
                try (PreparedStatement psIns = con.prepareStatement(insertBooking, Statement.RETURN_GENERATED_KEYS)) {
                    psIns.setString(1, pnr);
                    psIns.setString(2, passengers.get(0).name); // Primary passenger
                    psIns.setInt(3, trainId);
                    psIns.setDate(4, journeyDate);
                    psIns.setInt(5, seatsToBook);
                    psIns.setBigDecimal(6, total);
                    psIns.setString(7, bookedBy);
                    psIns.setString(8, transactionId);
                    psIns.setString(9, paymentMethod);
                    psIns.setBigDecimal(10, paidAmount);
                    psIns.executeUpdate();

                    ResultSet generatedKeys = psIns.getGeneratedKeys();
                    if (generatedKeys.next()) {
                        bookingId = generatedKeys.getInt(1);
                    } else {
                        throw new SQLException("Failed to get booking ID");
                    }
                }

                // Insert all passenger details
                try (PreparedStatement psPass = con.prepareStatement(insertPassenger)) {
                    for (PassengerInfo passenger : passengers) {
                        psPass.setInt(1, bookingId);
                        psPass.setString(2, passenger.name);
                        psPass.setInt(3, passenger.age);
                        psPass.setString(4, passenger.gender);
                        psPass.addBatch();
                    }
                    psPass.executeBatch();
                }

                con.commit();
                return pnr;
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    // OLD: Keep for backward compatibility
    public String bookTickets(String passengerName, int trainId, Date journeyDate, int seatsToBook, String bookedBy,
                              String transactionId, String paymentMethod, BigDecimal paidAmount) throws Exception {
        // Create single passenger for backward compatibility
        List<PassengerInfo> passengers = new ArrayList<>();
        passengers.add(new PassengerInfo(passengerName, 25, "Not Specified"));
        return bookTicketsWithPassengers(trainId, journeyDate, passengers, bookedBy, transactionId, paymentMethod, paidAmount);
    }

    public boolean cancelBooking(String pnr, String username) throws Exception {
        String select = "SELECT train_id, seats_booked, booked_by FROM bookings WHERE pnr=?";
        String delete = "DELETE FROM bookings WHERE pnr=?";
        String updateSeats = "UPDATE trains SET seats_available = seats_available + ? WHERE train_id=?";

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement psSel = con.prepareStatement(select)) {
                psSel.setString(1, pnr);
                ResultSet rs = psSel.executeQuery();
                if (!rs.next()) { con.rollback(); return false; }

                int trainId = rs.getInt("train_id");
                int seats = rs.getInt("seats_booked");
                String bookedBy = rs.getString("booked_by");

                if (!username.equals("admin") && !username.equals(bookedBy)) {
                    con.rollback();
                    return false;
                }

                // Update train seats
                try (PreparedStatement psUpd = con.prepareStatement(updateSeats)) {
                    psUpd.setInt(1, seats);
                    psUpd.setInt(2, trainId);
                    psUpd.executeUpdate();
                }

                // Delete booking (passengers will be deleted automatically due to CASCADE)
                try (PreparedStatement psDel = con.prepareStatement(delete)) {
                    psDel.setString(1, pnr);
                    psDel.executeUpdate();
                }

                con.commit();
                return true;
            } catch (Exception ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    private String generatePNR() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            int idx = (int) (Math.random() * chars.length());
            sb.append(chars.charAt(idx));
        }
        return sb.toString();
    }

    private String generateUniquePNR(Connection con) throws Exception {
        String pnr;
        do {
            pnr = generatePNR();
        } while (!isPNRUnique(con, pnr));
        return pnr;
    }

    private boolean isPNRUnique(Connection con, String pnr) throws Exception {
        String sql = "SELECT COUNT(*) FROM bookings WHERE pnr=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, pnr);
            ResultSet rs = ps.executeQuery();
            rs.next();
            return rs.getInt(1) == 0;
        }
    }
}
