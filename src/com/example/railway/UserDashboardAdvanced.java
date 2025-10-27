package com.example.railway;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;

public class UserDashboardAdvanced extends JFrame {

    private String username;
    private JPanel mainPanel;
    private CardLayout cardLayout;
    private JTable trainsTable, bookingsTable;
    private DefaultTableModel trainModel, bookingModel;

    private Color primaryBlue = new Color(52, 152, 219);
    private Color softGray = new Color(245, 247, 250);

    public UserDashboardAdvanced(String username) {
        this.username = username;
        setTitle("User Dashboard - " + username);
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initUI();
        loadTrains();
        loadBookings();
    }

    private void initUI() {
        getContentPane().setLayout(new BorderLayout());

        // Sidebar
        JPanel sidebar = new JPanel(new GridLayout(4, 1, 10, 10));
        sidebar.setBackground(primaryBlue);
        sidebar.setBorder(new EmptyBorder(30, 15, 30, 15));

        JButton trainsBtn = createSidebarButton("Available Trains");
        JButton bookingsBtn = createSidebarButton("My Bookings");
        JButton logoutBtn = createSidebarButton("Logout");

        sidebar.add(trainsBtn);
        sidebar.add(bookingsBtn);
        sidebar.add(logoutBtn);

        getContentPane().add(sidebar, BorderLayout.WEST);

        // Main panel
        mainPanel = new JPanel();
        cardLayout = new CardLayout();
        mainPanel.setLayout(cardLayout);
        mainPanel.setBackground(softGray);
        getContentPane().add(mainPanel, BorderLayout.CENTER);

        // Train Panel
        JPanel trainPanel = createSectionPanel("Available Trains");
        trainModel = new DefaultTableModel(new Object[]{"ID", "Name", "Source", "Destination", "Seats", "Fare"}, 0);
        trainsTable = new JTable(trainModel);
        trainsTable.setFillsViewportHeight(true);
        trainsTable.setRowHeight(25);
        trainsTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        // Search bar
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JLabel searchLabel = new JLabel("Search: ");
        JTextField searchField = new JTextField(20);
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        searchPanel.add(searchLabel);
        searchPanel.add(searchField);

        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(trainModel);
        trainsTable.setRowSorter(sorter);
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { filter(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { filter(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filter(); }

            private void filter() {
                String text = searchField.getText();
                if (text.trim().isEmpty()) sorter.setRowFilter(null);
                else sorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
            }
        });

        JButton bookBtn = createActionButton("Book Ticket");
        JPanel trainBottom = new JPanel(new FlowLayout(FlowLayout.CENTER));
        trainBottom.add(bookBtn);

        trainPanel.add(searchPanel, BorderLayout.NORTH);
        trainPanel.add(new JScrollPane(trainsTable), BorderLayout.CENTER);
        trainPanel.add(trainBottom, BorderLayout.SOUTH);
        mainPanel.add(trainPanel, "trains");

        // Booking Panel
        JPanel bookingPanel = createSectionPanel("My Bookings");
        bookingModel = new DefaultTableModel(new Object[]{"PNR", "Passenger", "Train", "Date", "Seats", "Fare"}, 0);
        bookingsTable = new JTable(bookingModel);
        bookingsTable.setFillsViewportHeight(true);
        bookingsTable.setRowHeight(25);
        bookingsTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JButton cancelBtn = createActionButton("Cancel Booking");
        JPanel bookingBottom = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bookingBottom.add(cancelBtn);

        bookingPanel.add(new JScrollPane(bookingsTable), BorderLayout.CENTER);
        bookingPanel.add(bookingBottom, BorderLayout.SOUTH);
        mainPanel.add(bookingPanel, "bookings");

        // Sidebar actions
        trainsBtn.addActionListener(e -> cardLayout.show(mainPanel, "trains"));
        bookingsBtn.addActionListener(e -> cardLayout.show(mainPanel, "bookings"));
        logoutBtn.addActionListener(e -> {
            dispose();
            new UnifiedLogin().setVisible(true);
        });

        // Button actions
        bookBtn.addActionListener(e -> bookTicket());
        cancelBtn.addActionListener(e -> cancelBooking());
    }

    private JButton createSidebarButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btn.setBackground(primaryBlue);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) { btn.setBackground(new Color(41, 128, 185)); }
            public void mouseExited(java.awt.event.MouseEvent evt) { btn.setBackground(primaryBlue); }
        });
        return btn;
    }

    private JButton createActionButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btn.setBackground(new Color(230, 245, 255));
        btn.setForeground(Color.DARK_GRAY);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createLineBorder(primaryBlue, 1));
        return btn;
    }

    private JPanel createSectionPanel(String titleText) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JLabel label = new JLabel(titleText, SwingConstants.CENTER);
        label.setFont(new Font("Segoe UI", Font.BOLD, 20));
        label.setForeground(primaryBlue);
        label.setBorder(new EmptyBorder(10, 0, 10, 0));

        panel.add(label, BorderLayout.NORTH);
        return panel;
    }

    // ------------------- Load Trains -------------------
    private void loadTrains() {
        trainModel.setRowCount(0);
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM trains")) {
            while (rs.next()) {
                trainModel.addRow(new Object[]{
                        rs.getInt("train_id"),
                        rs.getString("train_name"),
                        rs.getString("source"),
                        rs.getString("destination"),
                        rs.getInt("seats_available"),
                        rs.getBigDecimal("fare_per_seat")
                });
            }
        } catch (Exception ex) {
            showError(ex);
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
            while (rs.next()) {
                bookingModel.addRow(new Object[]{
                        rs.getString("pnr"),
                        rs.getString("passenger_name"),
                        rs.getString("train_name"),
                        rs.getDate("journey_date"),
                        rs.getInt("seats_booked"),
                        rs.getBigDecimal("total_fare")
                });
            }
        } catch (Exception ex) {
            showError(ex);
        }
    }

    // ------------------- Book Ticket -------------------
    private void bookTicket() {
        int row = trainsTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a train to book");
            return;
        }

        int trainId = (int) trainModel.getValueAt(row, 0);
        String trainName = trainModel.getValueAt(row, 1).toString();

        JTextField passengerField = new JTextField();
        JSpinner seatsSpinner = new JSpinner(new javax.swing.SpinnerNumberModel(1, 1, 10, 1));
        JTextField dateField = new JTextField(LocalDate.now().toString());

        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        panel.add(new JLabel("Train:")); panel.add(new JLabel(trainName));
        panel.add(new JLabel("Passenger Name:")); panel.add(passengerField);
        panel.add(new JLabel("Seats:")); panel.add(seatsSpinner);
        panel.add(new JLabel("Journey Date (YYYY-MM-DD):")); panel.add(dateField);

        if (JOptionPane.showConfirmDialog(this, panel, "Book Ticket", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION)
            return;

        String passenger = passengerField.getText().trim();
        int seatsToBook = (Integer) seatsSpinner.getValue();
        String dateStr = dateField.getText().trim();

        if (passenger.isEmpty() || dateStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields!");
            return;
        }

        try {
            java.sql.Date journeyDate = java.sql.Date.valueOf(dateStr);
            BookingDAO dao = new BookingDAO();
            String pnr = dao.bookTickets(passenger, trainId, journeyDate, seatsToBook, username);
            if (pnr != null) {
                JOptionPane.showMessageDialog(this, "Booking successful! PNR: " + pnr);
                loadTrains();
                loadBookings();
            } else {
                JOptionPane.showMessageDialog(this, "Booking failed: Not enough seats");
            }
        } catch (Exception ex) {
            showError(ex);
        }
    }

    // ------------------- Cancel Booking -------------------
    private void cancelBooking() {
        int row = bookingsTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a booking to cancel");
            return;
        }

        String pnr = (String) bookingModel.getValueAt(row, 0);
        try {
            BookingDAO dao = new BookingDAO();
            boolean success = dao.cancelBooking(pnr, username);
            if (success) {
                JOptionPane.showMessageDialog(this, "Booking cancelled successfully");
                loadTrains();
                loadBookings();
            } else {
                JOptionPane.showMessageDialog(this, "You can only cancel your own bookings");
            }
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void showError(Exception ex) {
        JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new UserDashboardAdvanced("user1").setVisible(true));
    }
}
