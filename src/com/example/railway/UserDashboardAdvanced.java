package com.example.railway;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class UserDashboardAdvanced extends JFrame {

    private String username;
    private JPanel mainPanel;
    private CardLayout cardLayout;
    private JTable trainsTable, bookingsTable;
    private DefaultTableModel trainModel, bookingModel;
    private BufferedImage backgroundImage;

    private Color primaryBlue = new Color(70, 130, 180);

    // Passenger Info inner class
    private static class PassengerInfo {
        String name;
        int age;
        String gender;

        PassengerInfo(String name, int age, String gender) {
            this.name = name;
            this.age = age;
            this.gender = gender;
        }
    }

    public UserDashboardAdvanced(String username) {
        this.username = username;
        setTitle("User Dashboard - " + username);
        setSize(1100, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initUI();
        loadTrains();
        loadBookings();
    }

    private void initUI() {
        // Load background image
        try {
            backgroundImage = ImageIO.read(new File("src/com/example/railway/images/train_bg.png"));
        } catch (Exception e) {
            System.out.println("Background image not found, using plain background.");
        }

        // Create background panel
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

        // Sidebar
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(new Color(70, 130, 180, 190));
        sidebar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(70, 130, 180), 2),
                BorderFactory.createEmptyBorder(30, 20, 30, 20)
        ));
        sidebar.setPreferredSize(new Dimension(220, getHeight()));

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

        // Main content
        JPanel contentWrapper = new JPanel(new BorderLayout());
        contentWrapper.setOpaque(false);
        contentWrapper.setBorder(new EmptyBorder(20, 20, 20, 20));

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.setOpaque(false);

        contentWrapper.add(mainPanel, BorderLayout.CENTER);
        backgroundPanel.add(contentWrapper, BorderLayout.CENTER);

        // Train Panel with NON-EDITABLE table
        JPanel trainPanel = createSectionPanel("Available Trains");
        trainModel = new DefaultTableModel(new Object[]{"ID", "Name", "Source", "Destination", "Seats", "Fare"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        trainsTable = new JTable(trainModel);
        trainsTable.setFillsViewportHeight(true);
        trainsTable.setRowHeight(28);
        trainsTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        trainsTable.setSelectionBackground(new Color(70, 130, 180, 100));
        trainsTable.setSelectionForeground(Color.BLACK);
        trainsTable.setGridColor(new Color(200, 200, 200));

        // ADVANCED SEARCH PANEL
        JPanel searchPanel = new JPanel();
        searchPanel.setLayout(new BoxLayout(searchPanel, BoxLayout.Y_AXIS));
        searchPanel.setOpaque(false);
        searchPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel searchTitle = new JLabel("🔍 Advanced Search");
        searchTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        searchTitle.setForeground(primaryBlue);
        searchTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        searchPanel.add(searchTitle);
        searchPanel.add(Box.createVerticalStrut(10));

        JPanel fieldsPanel = new JPanel(new GridLayout(1, 3, 15, 0));
        fieldsPanel.setOpaque(false);
        fieldsPanel.setMaximumSize(new Dimension(900, 80));

        JPanel namePanel = new JPanel(new BorderLayout(5, 0));
        namePanel.setOpaque(false);
        JLabel nameLabel = new JLabel("Train Name:");
        nameLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        nameLabel.setForeground(new Color(52, 73, 94));
        JTextField trainNameField = new JTextField();
        trainNameField.setFont(new Font("SansSerif", Font.PLAIN, 13));
        trainNameField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(primaryBlue, 1),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
        namePanel.add(nameLabel, BorderLayout.NORTH);
        namePanel.add(trainNameField, BorderLayout.CENTER);

        JPanel sourcePanel = new JPanel(new BorderLayout(5, 0));
        sourcePanel.setOpaque(false);
        JLabel sourceLabel = new JLabel("From (Source):");
        sourceLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        sourceLabel.setForeground(new Color(52, 73, 94));
        JTextField sourceField = new JTextField();
        sourceField.setFont(new Font("SansSerif", Font.PLAIN, 13));
        sourceField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(primaryBlue, 1),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
        sourcePanel.add(sourceLabel, BorderLayout.NORTH);
        sourcePanel.add(sourceField, BorderLayout.CENTER);

        JPanel destPanel = new JPanel(new BorderLayout(5, 0));
        destPanel.setOpaque(false);
        JLabel destLabel = new JLabel("To (Destination):");
        destLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        destLabel.setForeground(new Color(52, 73, 94));
        JTextField destField = new JTextField();
        destField.setFont(new Font("SansSerif", Font.PLAIN, 13));
        destField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(primaryBlue, 1),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
        destPanel.add(destLabel, BorderLayout.NORTH);
        destPanel.add(destField, BorderLayout.CENTER);

        fieldsPanel.add(namePanel);
        fieldsPanel.add(sourcePanel);
        fieldsPanel.add(destPanel);

        searchPanel.add(fieldsPanel);
        searchPanel.add(Box.createVerticalStrut(10));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttonPanel.setOpaque(false);

        JButton searchButton = new JButton("Search Trains");
        searchButton.setFont(new Font("SansSerif", Font.BOLD, 13));
        searchButton.setBackground(primaryBlue);
        searchButton.setForeground(Color.WHITE);
        searchButton.setOpaque(true);
        searchButton.setContentAreaFilled(true);
        searchButton.setBorderPainted(false);
        searchButton.setFocusPainted(false);
        searchButton.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        searchButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JButton clearButton = new JButton("Clear Filters");
        clearButton.setFont(new Font("SansSerif", Font.BOLD, 13));
        clearButton.setBackground(new Color(149, 165, 166));
        clearButton.setForeground(Color.WHITE);
        clearButton.setOpaque(true);
        clearButton.setContentAreaFilled(true);
        clearButton.setBorderPainted(false);
        clearButton.setFocusPainted(false);
        clearButton.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        clearButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        buttonPanel.add(searchButton);
        buttonPanel.add(clearButton);
        searchPanel.add(buttonPanel);

        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(trainModel);
        trainsTable.setRowSorter(sorter);

        searchButton.addActionListener(e -> {
            String trainName = trainNameField.getText().trim().toLowerCase();
            String source = sourceField.getText().trim().toLowerCase();
            String destination = destField.getText().trim().toLowerCase();

            if (trainName.isEmpty() && source.isEmpty() && destination.isEmpty()) {
                sorter.setRowFilter(null);
                return;
            }

            sorter.setRowFilter(new RowFilter<DefaultTableModel, Integer>() {
                @Override
                public boolean include(Entry<? extends DefaultTableModel, ? extends Integer> entry) {
                    String nameValue = entry.getStringValue(1).toLowerCase();
                    String sourceValue = entry.getStringValue(2).toLowerCase();
                    String destValue = entry.getStringValue(3).toLowerCase();

                    boolean nameMatch = trainName.isEmpty() || nameValue.contains(trainName);
                    boolean sourceMatch = source.isEmpty() || sourceValue.contains(source);
                    boolean destMatch = destination.isEmpty() || destValue.contains(destination);

                    return nameMatch && sourceMatch && destMatch;
                }
            });
        });

        clearButton.addActionListener(e -> {
            trainNameField.setText("");
            sourceField.setText("");
            destField.setText("");
            sorter.setRowFilter(null);
        });

        trainNameField.addActionListener(e -> searchButton.doClick());
        sourceField.addActionListener(e -> searchButton.doClick());
        destField.addActionListener(e -> searchButton.doClick());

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
        bookingModel = new DefaultTableModel(new Object[]{"PNR", "Passenger", "Train", "Date", "Seats", "Fare"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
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

        // Actions
        trainsBtn.addActionListener(e -> {
            cardLayout.show(mainPanel, "trains");
            loadTrains();
        });
        bookingsBtn.addActionListener(e -> {
            cardLayout.show(mainPanel, "bookings");
            loadBookings();
        });
        logoutBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to logout?",
                    "Confirm Logout",
                    JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                dispose();
                try {
                    new UnifiedLogin().setVisible(true);
                } catch (Exception ex) {
                    System.exit(0);
                }
            }
        });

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

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("SansSerif", Font.BOLD, 14));
        header.setBackground(primaryBlue);
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(header.getWidth(), 35));

        return scrollPane;
    }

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

    // UPDATED: Book Ticket with Passenger Details
    private void bookTicket() {
        int row = trainsTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a train to book", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int modelRow = trainsTable.convertRowIndexToModel(row);
        int trainId = (int) trainModel.getValueAt(modelRow, 0);
        String trainName = trainModel.getValueAt(modelRow, 1).toString();
        BigDecimal farePerSeat = (BigDecimal) trainModel.getValueAt(modelRow, 5);

        // Step 1: Ask for number of seats and journey date
        JSpinner seatsSpinner = new JSpinner(new javax.swing.SpinnerNumberModel(1, 1, 10, 1));
        JTextField dateField = new JTextField(LocalDate.now().toString());

        JPanel initialPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        initialPanel.add(new JLabel("Train:"));
        initialPanel.add(new JLabel(trainName));
        initialPanel.add(new JLabel("Number of Seats:"));
        initialPanel.add(seatsSpinner);
        initialPanel.add(new JLabel("Journey Date (YYYY-MM-DD):"));
        initialPanel.add(dateField);

        if (JOptionPane.showConfirmDialog(this, initialPanel, "Book Ticket - Step 1", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION)
            return;

        int seatsToBook = (Integer) seatsSpinner.getValue();
        String dateStr = dateField.getText().trim();

        if (dateStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter journey date!", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Step 2: Collect passenger details for each seat
        List<PassengerInfo> passengers = new ArrayList<>();

        for (int i = 1; i <= seatsToBook; i++) {
            JPanel passengerPanel = new JPanel(new GridLayout(4, 2, 10, 10));
            passengerPanel.setBorder(BorderFactory.createTitledBorder("Passenger " + i + " Details"));

            JTextField nameField = new JTextField();
            JSpinner ageSpinner = new JSpinner(new javax.swing.SpinnerNumberModel(25, 1, 120, 1));
            JComboBox<String> genderBox = new JComboBox<>(new String[]{"Male", "Female", "Other"});

            passengerPanel.add(new JLabel("Full Name:"));
            passengerPanel.add(nameField);
            passengerPanel.add(new JLabel("Age:"));
            passengerPanel.add(ageSpinner);
            passengerPanel.add(new JLabel("Gender:"));
            passengerPanel.add(genderBox);

            if (JOptionPane.showConfirmDialog(this, passengerPanel,
                    "Passenger Details - " + i + " of " + seatsToBook,
                    JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
                JOptionPane.showMessageDialog(this, "Booking cancelled.", "Cancelled", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Passenger name is required!", "Input Error", JOptionPane.ERROR_MESSAGE);
                i--; // Retry this passenger
                continue;
            }

            int age = (Integer) ageSpinner.getValue();
            String gender = (String) genderBox.getSelectedItem();

            passengers.add(new PassengerInfo(name, age, gender));
        }

        try {
            java.sql.Date journeyDate = java.sql.Date.valueOf(dateStr);
            BigDecimal totalAmount = farePerSeat.multiply(new BigDecimal(seatsToBook));

            // Step 3: Payment gateway
            PaymentGateway paymentGateway = new PaymentGateway(this, totalAmount, trainName, seatsToBook);
            paymentGateway.setVisible(true);

            if (!paymentGateway.isPaymentSuccessful()) {
                JOptionPane.showMessageDialog(this, "Payment cancelled. Booking not completed.", "Payment Cancelled", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String transactionId = paymentGateway.getTransactionId();
            String paymentMethod = paymentGateway.getPaymentMethod();

            // Step 4: Book ticket with passenger details
            BookingDAO dao = new BookingDAO();

            // Convert to BookingDAO.PassengerInfo
            List<BookingDAO.PassengerInfo> daoPassengers = new ArrayList<>();
            for (PassengerInfo p : passengers) {
                daoPassengers.add(new BookingDAO.PassengerInfo(p.name, p.age, p.gender));
            }

            String pnr = dao.bookTicketsWithPassengers(trainId, journeyDate, daoPassengers, username, transactionId, paymentMethod, totalAmount);

            if (pnr != null) {
                // Build passenger list for display
                StringBuilder passengerList = new StringBuilder();
                for (int i = 0; i < passengers.size(); i++) {
                    PassengerInfo p = passengers.get(i);
                    passengerList.append(String.format("%d. %s (%d yrs, %s)\n", i + 1, p.name, p.age, p.gender));
                }

                String message = String.format(
                        "✅ Booking Successful!\n\n" +
                                "PNR: %s\n" +
                                "Train: %s\n\n" +
                                "Passengers:\n%s\n" +
                                "Transaction ID: %s\n" +
                                "Amount Paid: ₹%.2f\n" +
                                "Payment Method: %s",
                        pnr, trainName, passengerList.toString(), transactionId, totalAmount, paymentMethod
                );
                JOptionPane.showMessageDialog(this, message, "Success", JOptionPane.INFORMATION_MESSAGE);
                loadTrains();
                loadBookings();
            } else {
                JOptionPane.showMessageDialog(this, "Booking failed: Not enough seats", "Booking Failed", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            showError(ex);
        }
    }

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
