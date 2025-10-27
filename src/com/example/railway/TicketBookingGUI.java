package com.example.railway;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.Date;
import java.math.BigDecimal;

public class TicketBookingGUI extends JFrame {

    private String username; // Logged-in user
    private JTable trainsTable, bookingsTable;
    private DefaultTableModel trainModel, bookingModel;

    public TicketBookingGUI(String username) {
        this.username = username;
        setTitle("Railway Ticket Booking - User: " + username);
        setSize(1000, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initUI();
        loadTrains();
        loadBookings();
    }

    private void initUI() {
        JTabbedPane tabs = new JTabbedPane();

        // --- Trains Tab ---
        JPanel trainPanel = new JPanel(new BorderLayout());
        trainModel = new DefaultTableModel(new Object[]{"ID", "Name", "Source", "Dest", "Seats", "Fare"},0);
        trainsTable = new JTable(trainModel);
        trainPanel.add(new JScrollPane(trainsTable), BorderLayout.CENTER);

        JButton bookBtn = new JButton("Book Ticket");
        trainPanel.add(bookBtn, BorderLayout.SOUTH);
        bookBtn.addActionListener(e -> bookTicket());
        tabs.add("Available Trains", trainPanel);

        // --- My Bookings Tab ---
        JPanel bookingPanel = new JPanel(new BorderLayout());
        bookingModel = new DefaultTableModel(new Object[]{"PNR","Passenger","Train","Date","Seats","Fare"},0);
        bookingsTable = new JTable(bookingModel);
        bookingPanel.add(new JScrollPane(bookingsTable), BorderLayout.CENTER);

        JButton cancelBtn = new JButton("Cancel Booking");
        bookingPanel.add(cancelBtn, BorderLayout.SOUTH);
        cancelBtn.addActionListener(e -> cancelBooking());
        tabs.add("My Bookings", bookingPanel);

        add(tabs);
    }

    // ------------------- Load Trains -------------------
    private void loadTrains() {
        trainModel.setRowCount(0);
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM trains")) {
            while(rs.next()) {
                trainModel.addRow(new Object[]{
                        rs.getInt("train_id"),
                        rs.getString("train_name"),
                        rs.getString("source"),
                        rs.getString("destination"),
                        rs.getInt("seats_available"),
                        rs.getBigDecimal("fare_per_seat")
                });
            }
        } catch(Exception ex) {
            JOptionPane.showMessageDialog(this,"Error loading trains: "+ex.getMessage());
        }
    }

    // ------------------- Load Bookings -------------------
    private void loadBookings() {
        bookingModel.setRowCount(0);
        String sql = "SELECT b.pnr, b.passenger_name, t.train_name, b.journey_date, b.seats_booked, b.total_fare " +
                "FROM bookings b JOIN trains t ON b.train_id=t.train_id WHERE b.booked_by=? ORDER BY b.booking_time DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            while(rs.next()) {
                bookingModel.addRow(new Object[]{
                        rs.getString("pnr"),
                        rs.getString("passenger_name"),
                        rs.getString("train_name"),
                        rs.getDate("journey_date"),
                        rs.getInt("seats_booked"),
                        rs.getBigDecimal("total_fare")
                });
            }
        } catch(Exception ex) {
            JOptionPane.showMessageDialog(this,"Error loading bookings: "+ex.getMessage());
        }
    }

    // ------------------- Book Ticket -------------------
    private void bookTicket() {
        int row = trainsTable.getSelectedRow();
        if(row < 0){ JOptionPane.showMessageDialog(this,"Select a train to book"); return; }

        int trainId = (int) trainModel.getValueAt(row,0);
        String passenger = JOptionPane.showInputDialog(this,"Enter Passenger Name:");
        String seatsStr = JOptionPane.showInputDialog(this,"Number of seats to book:");
        java.sql.Date journeyDate = java.sql.Date.valueOf(JOptionPane.showInputDialog(this,"Enter journey date (yyyy-mm-dd):"));

        try {
            int seatsToBook = Integer.parseInt(seatsStr);
            BookingDAO dao = new BookingDAO();
            String pnr = dao.bookTickets(passenger, trainId, journeyDate, seatsToBook, username); // Overload method with booked_by
            if(pnr != null) {
                JOptionPane.showMessageDialog(this,"Booking successful! PNR: "+pnr);
                loadTrains();
                loadBookings();
            } else {
                JOptionPane.showMessageDialog(this,"Booking failed: Not enough seats");
            }
        } catch(Exception ex) {
            JOptionPane.showMessageDialog(this,"Error booking ticket: "+ex.getMessage());
        }
    }

    // ------------------- Cancel Booking -------------------
    private void cancelBooking() {
        int row = bookingsTable.getSelectedRow();
        if(row < 0){ JOptionPane.showMessageDialog(this,"Select a booking to cancel"); return; }
        String pnr = (String) bookingModel.getValueAt(row,0);

        try {
            BookingDAO dao = new BookingDAO();
            boolean success = dao.cancelBooking(pnr, username); // Overload with booked_by check
            if(success) {
                JOptionPane.showMessageDialog(this,"Booking cancelled successfully");
                loadTrains();
                loadBookings();
            } else {
                JOptionPane.showMessageDialog(this,"You can only cancel your own bookings");
            }
        } catch(Exception ex) {
            JOptionPane.showMessageDialog(this,"Error cancelling booking: "+ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TicketBookingGUI("user1").setVisible(true));
    }
}
