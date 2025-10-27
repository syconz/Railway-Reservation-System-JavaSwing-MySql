package com.example.railway;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.math.BigDecimal;

public class BookingDAO {

    // --- Load all trains ---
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

    // --- Book tickets with PNR generation and booked_by ---
    public String bookTickets(String passengerName, int trainId, Date journeyDate, int seatsToBook, String bookedBy) throws Exception {
        String select = "SELECT seats_available, fare_per_seat FROM trains WHERE train_id=? FOR UPDATE";
        String update = "UPDATE trains SET seats_available = seats_available - ? WHERE train_id=?";
        String insert = "INSERT INTO bookings (pnr, passenger_name, train_id, journey_date, seats_booked, total_fare, booked_by) VALUES (?,?,?,?,?,?,?)";

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement psSel = con.prepareStatement(select)) {
                psSel.setInt(1, trainId);
                ResultSet rs = psSel.executeQuery();
                if (!rs.next()) { con.rollback(); return null; }

                int available = rs.getInt("seats_available");
                BigDecimal fare = rs.getBigDecimal("fare_per_seat");
                if (available < seatsToBook) { con.rollback(); return null; }

                BigDecimal total = fare.multiply(new BigDecimal(seatsToBook));
                String pnr = generateUniquePNR(con);

                // Update train seats
                try (PreparedStatement psUpd = con.prepareStatement(update)) {
                    psUpd.setInt(1, seatsToBook);
                    psUpd.setInt(2, trainId);
                    psUpd.executeUpdate();
                }

                // Insert booking with booked_by
                try (PreparedStatement psIns = con.prepareStatement(insert)) {
                    psIns.setString(1, pnr);
                    psIns.setString(2, passengerName);
                    psIns.setInt(3, trainId);
                    psIns.setDate(4, journeyDate);
                    psIns.setInt(5, seatsToBook);
                    psIns.setBigDecimal(6, total);
                    psIns.setString(7, bookedBy); // <--- store username
                    psIns.executeUpdate();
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

    // --- Cancel booking with role check ---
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

                // Users can only cancel their own bookings; admins can cancel any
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

                // Delete booking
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

    // --- Generate random PNR ---
    private String generatePNR() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            int idx = (int) (Math.random() * chars.length());
            sb.append(chars.charAt(idx));
        }
        return sb.toString();
    }

    // --- Generate unique PNR ---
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
