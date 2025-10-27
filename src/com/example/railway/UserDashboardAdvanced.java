package com.example.railway;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import java.sql.*;
import java.time.LocalDate;

public class UserDashboardAdvanced extends JFrame {

    private String username;
    private JPanel mainPanel;
    private CardLayout cardLayout;
    private JTable trainsTable, bookingsTable;
    private DefaultTableModel trainModel, bookingModel;
    private BufferedImage backgroundImage;

    private Color primaryBlue = new Color(70, 130, 180);

    public UserDashboardAdvanced(String username) {
        this.username = username;
        setTitle("User Dashboard - " + username);
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initUI();
        loadTrains();
        loadBookings();
    }

    private void initUI() {
        // Load background image (SAME as UnifiedLogin and AdminDashboard)
        try {
            backgroundImage = ImageIO.read(new File("src/com/example/railway/images/train_bg.png"));
        } catch (Exception e) {
            System.out.println("Background image not found, using plain background.");
        }

        // Create background panel with SAME paintComponent logic
        JPanel backgroundPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (backgroundImage != null) {
                    g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
                } else {
                    g.setColor(Color.LIGHT_GRAY);
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
            }
        };
        backgroundPanel.setOpaque(true);
        setContentPane(backgroundPanel);

        // Sidebar with semi-transparent background (SAME as AdminDashboard)
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(new Color(70, 130, 180, 190));
        sidebar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(70, 130, 180), 2),
                BorderFactory.createEmptyBorder(30, 20, 30, 20)
        ));
        sidebar.setPreferredSize(new Dimension(220, getHeight()));

        // Add welcome label to sidebar
        JLabel welcomeLabel = new JLabel("<html><div style='text-align: center;'>Welcome<br>" + username + "</div></html>");
        welcomeLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        welcomeLabel.setForeground(Color.WHITE);
        welcomeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(welcomeLabel);
        sidebar.add(Box.createVerticalStrut(30));

        JButton trainsBtn = createSidebarButton("Available Trains");
        JButton bookingsBtn = createSidebarButton("My Bookings");
        JButton logoutBtn = createSidebarButton("Logout");

        sidebar.add(trainsBtn);
        sidebar.add(Box.createVerticalStrut(15));
        sidebar.add(bookingsBtn);
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(logoutBtn);
        sidebar.add(Box.createVerticalStrut(20));

        backgroundPanel.add(sidebar, BorderLayout.WEST);

        // Main content with padding and transparency
        JPanel contentWrapper = new JPanel(new BorderLayout());
        contentWrapper.setOpaque(false);
        contentWrapper.setBorder(new EmptyBorder(20, 20, 20, 20));

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.setOpaque(false);

        contentWrapper.add(mainPanel, BorderLayout.CENTER);
        backgroundPanel.add(contentWrapper, BorderLayout.CENTER);

        // Train Panel
        JPanel trainPanel = createSectionPanel("Available Trains");
        trainModel = new DefaultTableModel(new Object[]{"ID", "Name", "Source", "Destination", "Seats", "Fare"}, 0);
        trainsTable = new JTable(trainModel);
        trainsTable.setFillsViewportHeight(true);
        trainsTable.setRowHeight(28);
        trainsTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        trainsTable.setSelectionBackground(new Color(70, 130, 180, 100));
        trainsTable.setSelectionForeground(Color.BLACK);
        trainsTable.setGridColor(new Color(200, 200, 200));

        // Search bar with styling
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        searchPanel.setOpaque(false);
        JLabel searchLabel = new JLabel("Search: ");
        searchLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        searchLabel.setForeground(primaryBlue);
        JTextField searchField = new JTextField(20);
        searchField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(primaryBlue, 1),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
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

        JButton bookBtn = createActionButton("🎫 Book Ticket");
        JPanel trainBottom = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 15));
        trainBottom.setOpaque(false);
        trainBottom.add(bookBtn);

        JScrollPane trainScroll = createStyledScrollPane(trainsTable);
        trainPanel.add(searchPanel, BorderLayout.NORTH);
        trainPanel.add(trainScroll, BorderLayout.CENTER);
        trainPanel.add(trainBottom, BorderLayout.SOUTH);
        mainPanel.add(trainPanel, "trains");

        // Booking Panel
        JPanel bookingPanel = createSectionPanel("My Bookings");
        bookingModel = new DefaultTableModel(new Object[]{"PNR", "Passenger", "Train", "Date", "Seats", "Fare"}, 0);
        bookingsTable = new JTable(bookingModel);
        bookingsTable.setFillsViewportHeight(true);
        bookingsTable.setRowHeight(28);
        bookingsTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        bookingsTable.setSelectionBackground(new Color(70, 130, 180, 100));
        bookingsTable.setSelectionForeground(Color.BLACK);
        bookingsTable.setGridColor(new Color(200, 200, 200));

        JButton cancelBtn = createActionButton("❌ Cancel Booking");
        cancelBtn.setBackground(new Color(220, 53, 69));
        cancelBtn.setForeground(Color.WHITE);
        cancelBtn.setOpaque(true);
        cancelBtn.setContentAreaFilled(true);

        JPanel bookingBottom = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 15));
        bookingBottom.setOpaque(false);
        bookingBottom.add(cancelBtn);

        JScrollPane bookingScroll = createStyledScrollPane(bookingsTable);
        bookingPanel.add(bookingScroll, BorderLayout.CENTER);
        bookingPanel.add(bookingBottom, BorderLayout.SOUTH);
        mainPanel.add(bookingPanel, "bookings");

        // Sidebar actions
        trainsBtn.addActionListener(e -> {
            cardLayout.show(mainPanel, "trains");
            loadTrains();
        });
        bookingsBtn.addActionListener(e -> {
            cardLayout.show(mainPanel, "bookings");
            loadBookings();
        });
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
        btn.setFont(new Font("SansSerif", Font.BOLD, 16));
        btn.setBackground(new Color(255, 255, 255, 230));
        btn.setForeground(primaryBlue);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(primaryBlue, 1, true),
                BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(180, 50));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(primaryBlue);
                btn.setForeground(Color.WHITE);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(new Color(255, 255, 255, 230));
                btn.setForeground(primaryBlue);
            }
        });
        return btn;
    }

    private JButton createActionButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 14));
        btn.setBackground(primaryBlue);
        btn.setForeground(Color.WHITE);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setBorderPainted(true);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(50, 100, 150), 2),
                BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(160, 45));

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(btn.getBackground().darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                if (btn.getBackground().getRed() > 150 && btn.getBackground().getGreen() < 100) {
                    btn.setBackground(new Color(220, 53, 69));
                } else {
                    btn.setBackground(primaryBlue);
                }
            }
        });

        return btn;
    }

    private JPanel createSectionPanel(String titleText) {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(new Color(255, 255, 255, 190));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(70, 130, 180), 2),
                BorderFactory.createEmptyBorder(25, 25, 25, 25)
        ));

        JLabel label = new JLabel(titleText, SwingConstants.CENTER);
        label.setFont(new Font("SansSerif", Font.BOLD, 24));
        label.setForeground(primaryBlue);
        panel.add(label, BorderLayout.NORTH);

        return panel;
    }

    private JScrollPane createStyledScrollPane(JTable table) {
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(70, 130, 180), 1));

        // Style table header
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("SansSerif", Font.BOLD, 14));
        header.setBackground(primaryBlue);
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(header.getWidth(), 35));

        return scrollPane;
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
            JOptionPane.showMessageDialog(this, "Select a train to book", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Convert row index in case of sorting/filtering
        int modelRow = trainsTable.convertRowIndexToModel(row);
        int trainId = (int) trainModel.getValueAt(modelRow, 0);
        String trainName = trainModel.getValueAt(modelRow, 1).toString();

        JTextField passengerField = new JTextField();
        JSpinner seatsSpinner = new JSpinner(new javax.swing.SpinnerNumberModel(1, 1, 10, 1));
        JTextField dateField = new JTextField(LocalDate.now().toString());

        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));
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
            JOptionPane.showMessageDialog(this, "Please fill all fields!", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            java.sql.Date journeyDate = java.sql.Date.valueOf(dateStr);
            BookingDAO dao = new BookingDAO();
            String pnr = dao.bookTickets(passenger, trainId, journeyDate, seatsToBook, username);
            if (pnr != null) {
                JOptionPane.showMessageDialog(this, "Booking successful! PNR: " + pnr, "Success", JOptionPane.INFORMATION_MESSAGE);
                loadTrains();
                loadBookings();
            } else {
                JOptionPane.showMessageDialog(this, "Booking failed: Not enough seats", "Booking Failed", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            showError(ex);
        }
    }

    // ------------------- Cancel Booking -------------------
    private void cancelBooking() {
        int row = bookingsTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a booking to cancel", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String pnr = (String) bookingModel.getValueAt(row, 0);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to cancel booking with PNR: " + pnr + "?",
                "Confirm Cancellation",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            BookingDAO dao = new BookingDAO();
            boolean success = dao.cancelBooking(pnr, username);
            if (success) {
                JOptionPane.showMessageDialog(this, "Booking cancelled successfully", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadTrains();
                loadBookings();
            } else {
                JOptionPane.showMessageDialog(this, "You can only cancel your own bookings", "Access Denied", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void showError(Exception ex) {
        JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        ex.printStackTrace();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new UserDashboardAdvanced("user1").setVisible(true));
    }
}
