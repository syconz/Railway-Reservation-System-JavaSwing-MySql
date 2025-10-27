package com.example.railway;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class AdminDashboardAdvanced extends JFrame {

    private CardLayout cardLayout;
    private JPanel mainPanel;
    private JTable trainsTable, usersTable, bookingsTable;
    private Color primaryBlue = new Color(52, 152, 219);
    private Color softGray = new Color(245, 247, 250);

    public AdminDashboardAdvanced(String adminName) {
        setTitle("Admin Dashboard - Railway Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 650);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Sidebar Navigation
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new GridLayout(5, 1, 10, 10));
        sidebar.setBackground(primaryBlue);
        sidebar.setBorder(new EmptyBorder(30, 15, 30, 15));

        JButton trainsBtn = createSidebarButton("Manage Trains");
        JButton usersBtn = createSidebarButton("Manage Users");
        JButton bookingsBtn = createSidebarButton("View Bookings");
        JButton logoutBtn = createSidebarButton("Logout");

        sidebar.add(trainsBtn);
        sidebar.add(usersBtn);
        sidebar.add(bookingsBtn);
        sidebar.add(logoutBtn);

        add(sidebar, BorderLayout.WEST);

        // Main Content
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.setBackground(softGray);

        JPanel trainPanel = createSectionPanel("Train Management");
        JPanel userPanel = createSectionPanel("User Management");
        JPanel bookingPanel = createSectionPanel("Bookings Overview");

        // Tables
        trainsTable = new JTable();
        usersTable = new JTable();
        bookingsTable = new JTable();

        // Buttons
        JPanel trainBtnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        JButton addTrainBtn = createActionButton("Add Train");
        JButton editTrainBtn = createActionButton("Edit Train");
        JButton deleteTrainBtn = createActionButton("Delete Train");
        trainBtnPanel.add(addTrainBtn);
        trainBtnPanel.add(editTrainBtn);
        trainBtnPanel.add(deleteTrainBtn);

        JPanel usersBtnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        JButton addUserBtn = createActionButton("Add User");
        JButton editUserBtn = createActionButton("Edit User");
        JButton deleteUserBtn = createActionButton("Delete User");
        usersBtnPanel.add(addUserBtn);
        usersBtnPanel.add(editUserBtn);
        usersBtnPanel.add(deleteUserBtn);

        // Add to panels
        trainPanel.add(new JScrollPane(trainsTable), BorderLayout.CENTER);
        trainPanel.add(trainBtnPanel, BorderLayout.SOUTH);

        userPanel.add(new JScrollPane(usersTable), BorderLayout.CENTER);
        userPanel.add(usersBtnPanel, BorderLayout.SOUTH);

        bookingPanel.add(new JScrollPane(bookingsTable), BorderLayout.CENTER);

        mainPanel.add(trainPanel, "trains");
        mainPanel.add(userPanel, "users");
        mainPanel.add(bookingPanel, "bookings");

        add(mainPanel, BorderLayout.CENTER);

        // Button Actions
        trainsBtn.addActionListener(e -> {
            cardLayout.show(mainPanel, "trains");
            loadTrains();
            mainPanel.revalidate();
            mainPanel.repaint();
        });

        usersBtn.addActionListener(e -> {
            cardLayout.show(mainPanel, "users");
            loadUsers();
            mainPanel.revalidate();
            mainPanel.repaint();
        });

        bookingsBtn.addActionListener(e -> {
            cardLayout.show(mainPanel, "bookings");
            loadBookings();
            mainPanel.revalidate();
            mainPanel.repaint();
        });

        logoutBtn.addActionListener(e -> {
            dispose();
            new UnifiedLogin().setVisible(true);
        });

        // Train actions
        addTrainBtn.addActionListener(e -> addTrain());
        editTrainBtn.addActionListener(e -> editTrain());
        deleteTrainBtn.addActionListener(e -> deleteTrain());

        // User actions
        addUserBtn.addActionListener(e -> addUser());
        editUserBtn.addActionListener(e -> editUser());
        deleteUserBtn.addActionListener(e -> deleteUser());

        loadTrains();
        mainPanel.revalidate();
        mainPanel.repaint();
    }

    // 🔹 UI Helpers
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
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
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

    // 🔹 Database Loading
    private void loadTrains() {
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM trains")) {
            trainsTable.setModel(buildTableModel(rs));
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void loadUsers() {
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM users")) {
            usersTable.setModel(buildTableModel(rs));
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void loadBookings() {
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM bookings")) {
            bookingsTable.setModel(buildTableModel(rs));
        } catch (Exception ex) {
            showError(ex);
        }
    }

    // 🔹 Train CRUD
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
                loadTrains();
            } catch (Exception ex) {
                showError(ex);
            }
        }
    }

    private void editTrain() {
        int row = trainsTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a train to edit.");
            return;
        }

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
                loadTrains();
            } catch (Exception ex) {
                showError(ex);
            }
        }
    }

    private void deleteTrain() {
        int row = trainsTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a train to delete.");
            return;
        }

        int id = (int) trainsTable.getValueAt(row, 0);
        if (JOptionPane.showConfirmDialog(this, "Delete selected train?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement("DELETE FROM trains WHERE train_id=?")) {
                ps.setInt(1, id);
                ps.executeUpdate();
                loadTrains();
            } catch (Exception ex) {
                showError(ex);
            }
        }
    }

    // 🔹 User CRUD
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
                loadUsers();
            } catch (Exception ex) {
                showError(ex);
            }
        }
    }

    private void editUser() {
        int row = usersTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a user to edit.");
            return;
        }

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
                loadUsers();
            } catch (Exception ex) {
                showError(ex);
            }
        }
    }

    private void deleteUser() {
        int row = usersTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a user to delete.");
            return;
        }

        int id = (int) usersTable.getValueAt(row, 0);
        if (JOptionPane.showConfirmDialog(this, "Delete selected user?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement("DELETE FROM users WHERE id=?")) {
                ps.setInt(1, id);
                ps.executeUpdate();
                loadUsers();
            } catch (Exception ex) {
                showError(ex);
            }
        }
    }

    // 🔹 Utility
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
