package com.example.railway;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import java.sql.*;

public class AdminDashboardAdvanced extends JFrame {

    private CardLayout cardLayout;
    private JPanel mainPanel;
    private JTable trainsTable, usersTable, bookingsTable;
    private Color primaryBlue = new Color(70, 130, 180);
    private BufferedImage backgroundImage;

    public AdminDashboardAdvanced(String adminName) {
        setTitle("Admin Dashboard - Railway Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 700);
        setLocationRelativeTo(null);

        // Load background image (same as login page)
        try {
            backgroundImage = ImageIO.read(new File("src/com/example/railway/images/train_bg.png"));
        } catch (Exception e) {
            System.out.println("Background image not found, using plain background.");
        }

        // Create background panel (NO overlay - just like UnifiedLogin)
        JPanel bgPanel = new JPanel(new BorderLayout()) {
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
        bgPanel.setOpaque(true);
        setContentPane(bgPanel);

        // Sidebar with semi-transparent background
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(new Color(70, 130, 180, 200));
        sidebar.setBorder(new EmptyBorder(30, 20, 30, 20));
        sidebar.setPreferredSize(new Dimension(220, getHeight()));

        // Add logo/title to sidebar
        JLabel dashboardTitle = new JLabel("Admin Panel");
        dashboardTitle.setFont(new Font("SansSerif", Font.BOLD, 20));
        dashboardTitle.setForeground(Color.WHITE);
        dashboardTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(dashboardTitle);
        sidebar.add(Box.createVerticalStrut(30));

        JButton trainsBtn = createSidebarButton("Manage Trains");
        JButton usersBtn = createSidebarButton("Manage Users");
        JButton bookingsBtn = createSidebarButton("View Bookings");
        JButton logoutBtn = createSidebarButton("Logout");

        sidebar.add(trainsBtn);
        sidebar.add(Box.createVerticalStrut(15));
        sidebar.add(usersBtn);
        sidebar.add(Box.createVerticalStrut(15));
        sidebar.add(bookingsBtn);
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(logoutBtn);
        sidebar.add(Box.createVerticalStrut(20));

        bgPanel.add(sidebar, BorderLayout.WEST);

        // Main content with padding
        JPanel contentWrapper = new JPanel(new BorderLayout());
        contentWrapper.setOpaque(false);
        contentWrapper.setBorder(new EmptyBorder(20, 20, 20, 20));

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.setOpaque(false);

        contentWrapper.add(mainPanel, BorderLayout.CENTER);
        bgPanel.add(contentWrapper, BorderLayout.CENTER);

        JPanel trainPanel = createSectionPanel("Train Management");
        JPanel userPanel = createSectionPanel("User Management");
        JPanel bookingPanel = createSectionPanel("Bookings Overview");

        // Tables with improved styling
        trainsTable = createStyledTable();
        usersTable = createStyledTable();
        bookingsTable = createStyledTable();

        // Train buttons panel - FIXED VERSION
        JPanel trainBtnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 15));
        trainBtnPanel.setOpaque(true);
        trainBtnPanel.setBackground(new Color(255, 255, 255, 190));
        trainBtnPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton addTrainBtn = createActionButton("➕ Add Train");
        JButton editTrainBtn = createActionButton("✏️ Edit Train");
        JButton deleteTrainBtn = createActionButton("🗑️ Delete Train");

        // Explicitly set delete button colors
        deleteTrainBtn.setBackground(new Color(220, 53, 69));
        deleteTrainBtn.setForeground(Color.WHITE);
        deleteTrainBtn.setOpaque(true);
        deleteTrainBtn.setContentAreaFilled(true);

        trainBtnPanel.add(addTrainBtn);
        trainBtnPanel.add(editTrainBtn);
        trainBtnPanel.add(deleteTrainBtn);

        // User buttons panel - FIXED VERSION
        JPanel usersBtnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 15));
        usersBtnPanel.setOpaque(true);
        usersBtnPanel.setBackground(new Color(255, 255, 255, 190));
        usersBtnPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton addUserBtn = createActionButton("➕ Add User");
        JButton editUserBtn = createActionButton("✏️ Edit User");
        JButton deleteUserBtn = createActionButton("🗑️ Delete User");

        // Explicitly set delete button colors
        deleteUserBtn.setBackground(new Color(220, 53, 69));
        deleteUserBtn.setForeground(Color.WHITE);
        deleteUserBtn.setOpaque(true);
        deleteUserBtn.setContentAreaFilled(true);

        usersBtnPanel.add(addUserBtn);
        usersBtnPanel.add(editUserBtn);
        usersBtnPanel.add(deleteUserBtn);

        // Add scroll tables to panels
        JScrollPane trainScroll = createStyledScrollPane(trainsTable);
        JScrollPane userScroll = createStyledScrollPane(usersTable);
        JScrollPane bookingScroll = createStyledScrollPane(bookingsTable);

        trainPanel.add(trainScroll, BorderLayout.CENTER);
        trainPanel.add(trainBtnPanel, BorderLayout.SOUTH);
        userPanel.add(userScroll, BorderLayout.CENTER);
        userPanel.add(usersBtnPanel, BorderLayout.SOUTH);
        bookingPanel.add(bookingScroll, BorderLayout.CENTER);

        mainPanel.add(trainPanel, "trains");
        mainPanel.add(userPanel, "users");
        mainPanel.add(bookingPanel, "bookings");

        // Sidebar actions
        trainsBtn.addActionListener(e -> {
            cardLayout.show(mainPanel, "trains");
            loadTrains();
        });

        usersBtn.addActionListener(e -> {
            cardLayout.show(mainPanel, "users");
            loadUsers();
        });

        bookingsBtn.addActionListener(e -> {
            cardLayout.show(mainPanel, "bookings");
            loadBookings();
        });

        logoutBtn.addActionListener(e -> {
            dispose();
            new UnifiedLogin().setVisible(true);
        });

        // Train CRUD actions
        addTrainBtn.addActionListener(e -> addTrain());
        editTrainBtn.addActionListener(e -> editTrain());
        deleteTrainBtn.addActionListener(e -> deleteTrain());

        // User CRUD actions
        addUserBtn.addActionListener(e -> addUser());
        editUserBtn.addActionListener(e -> editUser());
        deleteUserBtn.addActionListener(e -> deleteUser());

        // Load default
        loadTrains();
    }

    // ---------- UI Helpers - FIXED VERSION ----------
    private JButton createSidebarButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 16));
        btn.setBackground(new Color(70, 130, 180));
        btn.setForeground(Color.WHITE);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(180, 50));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(new Color(41, 128, 185));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(new Color(70, 130, 180));
            }
        });
        return btn;
    }

    private JButton createActionButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 14));
        btn.setBackground(primaryBlue);
        btn.setForeground(Color.WHITE);
        btn.setOpaque(true); // FIXED - Ensures button is opaque
        btn.setContentAreaFilled(true); // FIXED - Fills the content area with background color
        btn.setBorderPainted(true); // FIXED - Paints the border
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(50, 100, 150), 2),
                BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(150, 45));

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(btn.getBackground().darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                // Check if it's the delete button (red) - improved detection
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
        panel.setOpaque(true);
        panel.setBackground(new Color(255, 255, 255, 190));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(70, 130, 180), 3),
                BorderFactory.createEmptyBorder(25, 25, 25, 25)
        ));

        JLabel label = new JLabel(titleText, SwingConstants.CENTER);
        label.setFont(new Font("SansSerif", Font.BOLD, 24));
        label.setForeground(primaryBlue);
        panel.add(label, BorderLayout.NORTH);
        return panel;
    }

    private JTable createStyledTable() {
        JTable table = new JTable();
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setRowHeight(28);
        table.setGridColor(new Color(200, 200, 200));
        table.setSelectionBackground(new Color(70, 130, 180, 100));
        table.setSelectionForeground(Color.BLACK);
        return table;
    }

    private JScrollPane createStyledScrollPane(JTable table) {
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBackground(Color.WHITE);
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(70, 130, 180), 1));

        // Style table header
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("SansSerif", Font.BOLD, 14));
        header.setBackground(primaryBlue);
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(header.getWidth(), 35));

        return scrollPane;
    }

    // ---------- Database methods remain unchanged ----------
    private void loadTrains() {
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM trains")) {
            trainsTable.setModel(buildTableModel(rs));
        } catch (Exception ex) { showError(ex); }
    }

    private void loadUsers() {
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM users")) {
            usersTable.setModel(buildTableModel(rs));
        } catch (Exception ex) { showError(ex); }
    }

    private void loadBookings() {
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM bookings")) {
            bookingsTable.setModel(buildTableModel(rs));
        } catch (Exception ex) { showError(ex); }
    }

    // ---------- CRUD methods remain unchanged ----------
    private void addTrain() {
        JTextField name = new JTextField();
        JTextField src = new JTextField();
        JTextField dest = new JTextField();
        JSpinner seats = new JSpinner(new javax.swing.SpinnerNumberModel(100, 1, 1000, 1));
        JSpinner fare = new JSpinner(new javax.swing.SpinnerNumberModel(100.0, 10.0, 10000.0, 10.0));

        Object[] msg = {"Train Name:", name, "Source:", src, "Destination:", dest, "Seats:", seats, "Fare:", fare};
        if (JOptionPane.showConfirmDialog(this, msg, "Add Train", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement("INSERT INTO trains (train_name, source, destination, seats_available, fare_per_seat) VALUES (?, ?, ?, ?, ?)")) {
                ps.setString(1, name.getText());
                ps.setString(2, src.getText());
                ps.setString(3, dest.getText());
                ps.setInt(4, (Integer) seats.getValue());
                ps.setDouble(5, (Double) fare.getValue());
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Train added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadTrains();
            } catch (Exception ex) { showError(ex); }
        }
    }

    private void editTrain() {
        int row = trainsTable.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Please select a train to edit.", "No Selection", JOptionPane.WARNING_MESSAGE); return; }

        int id = (int) trainsTable.getValueAt(row, 0);
        String name = trainsTable.getValueAt(row, 1).toString();
        String src = trainsTable.getValueAt(row, 2).toString();
        String dest = trainsTable.getValueAt(row, 3).toString();

        JSpinner seats = new JSpinner(new javax.swing.SpinnerNumberModel((int) trainsTable.getValueAt(row, 4), 1, 1000, 1));
        JSpinner fare = new JSpinner(new javax.swing.SpinnerNumberModel(Double.parseDouble(trainsTable.getValueAt(row, 5).toString()), 10.0, 10000.0, 10.0));

        JTextField nameField = new JTextField(name);
        JTextField srcField = new JTextField(src);
        JTextField destField = new JTextField(dest);

        Object[] msg = {"Train Name:", nameField, "Source:", srcField, "Destination:", destField, "Seats:", seats, "Fare:", fare};
        if (JOptionPane.showConfirmDialog(this, msg, "Edit Train", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement("UPDATE trains SET train_name=?, source=?, destination=?, seats_available=?, fare_per_seat=? WHERE train_id=?")) {
                ps.setString(1, nameField.getText());
                ps.setString(2, srcField.getText());
                ps.setString(3, destField.getText());
                ps.setInt(4, (Integer) seats.getValue());
                ps.setDouble(5, (Double) fare.getValue());
                ps.setInt(6, id);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Train updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadTrains();
            } catch (Exception ex) { showError(ex); }
        }
    }

    private void deleteTrain() {
        int row = trainsTable.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Please select a train to delete.", "No Selection", JOptionPane.WARNING_MESSAGE); return; }

        int id = (int) trainsTable.getValueAt(row, 0);
        if (JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this train?", "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION) {
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement("DELETE FROM trains WHERE train_id=?")) {
                ps.setInt(1, id);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Train deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadTrains();
            } catch (Exception ex) { showError(ex); }
        }
    }

    private void addUser() {
        JTextField username = new JTextField();
        JTextField fullName = new JTextField();
        JTextField password = new JTextField();
        JComboBox<String> role = new JComboBox<>(new String[]{"admin", "user"});

        Object[] msg = {"Username:", username, "Full Name:", fullName, "Password:", password, "Role:", role};
        if (JOptionPane.showConfirmDialog(this, msg, "Add User", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement("INSERT INTO users (username, full_name, password, role) VALUES (?, ?, ?, ?)")) {
                ps.setString(1, username.getText());
                ps.setString(2, fullName.getText());
                ps.setString(3, password.getText());
                ps.setString(4, (String) role.getSelectedItem());
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "User added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadUsers();
            } catch (Exception ex) { showError(ex); }
        }
    }

    private void editUser() {
        int row = usersTable.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Please select a user to edit.", "No Selection", JOptionPane.WARNING_MESSAGE); return; }

        int id = (int) usersTable.getValueAt(row, 0);
        String username = usersTable.getValueAt(row, 1).toString();
        String fullName = usersTable.getValueAt(row, 2).toString();
        String roleStr = usersTable.getValueAt(row, 4).toString();

        JTextField usernameField = new JTextField(username);
        JTextField fullNameField = new JTextField(fullName);
        JComboBox<String> role = new JComboBox<>(new String[]{"admin", "user"});
        role.setSelectedItem(roleStr);

        Object[] msg = {"Username:", usernameField, "Full Name:", fullNameField, "Role:", role};
        if (JOptionPane.showConfirmDialog(this, msg, "Edit User", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement("UPDATE users SET username=?, full_name=?, role=? WHERE id=?")) {
                ps.setString(1, usernameField.getText());
                ps.setString(2, fullNameField.getText());
                ps.setString(3, (String) role.getSelectedItem());
                ps.setInt(4, id);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "User updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadUsers();
            } catch (Exception ex) { showError(ex); }
        }
    }

    private void deleteUser() {
        int row = usersTable.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Please select a user to delete.", "No Selection", JOptionPane.WARNING_MESSAGE); return; }

        int id = (int) usersTable.getValueAt(row, 0);
        if (JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this user?", "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION) {
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement("DELETE FROM users WHERE id=?")) {
                ps.setInt(1, id);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "User deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadUsers();
            } catch (Exception ex) { showError(ex); }
        }
    }

    // ---------- Utility methods remain unchanged ----------
    private DefaultTableModel buildTableModel(ResultSet rs) throws Exception {
        ResultSetMetaData meta = rs.getMetaData();
        int colCount = meta.getColumnCount();
        String[] cols = new String[colCount];
        for (int i = 0; i < colCount; i++) cols[i] = meta.getColumnName(i + 1);

        DefaultTableModel model = new DefaultTableModel(cols, 0);
        while (rs.next()) {
            Object[] row = new Object[colCount];
            for (int i = 0; i < colCount; i++) row[i] = rs.getObject(i + 1);
            model.addRow(row);
        }
        return model;
    }

    private void showError(Exception ex) {
        JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AdminDashboardAdvanced("Admin").setVisible(true));
    }
}
