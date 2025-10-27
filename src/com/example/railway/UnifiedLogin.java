package com.example.railway;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class UnifiedLogin extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton, clearButton;
    private JLabel titleLabel, footerLabel, userLabel, passLabel;

    public UnifiedLogin() {
        // Frame setup
        setTitle("Railway Ticket Booking - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(550, 400);
        setLocationRelativeTo(null);
        setResizable(false);

        // Theme colors
        Color primaryBlue = new Color(70, 130, 180);
        Color accentGray = new Color(245, 245, 245);
        Font fontMain = new Font("SansSerif", Font.BOLD, 20);
        Font fontSmall = new Font("SansSerif", Font.PLAIN, 16);

        // Main panel
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 12, 12, 12);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Title
        titleLabel = new JLabel("Railway Ticket Booking System", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        titleLabel.setForeground(primaryBlue);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(titleLabel, gbc);

        // Username label
        userLabel = new JLabel("Username:");
        userLabel.setFont(fontSmall);
        userLabel.setForeground(Color.BLACK);
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        panel.add(userLabel, gbc);

        // Username field
        usernameField = new JTextField(15);
        usernameField.setEditable(true);
        usernameField.setFont(fontSmall);
        usernameField.setBackground(accentGray);
        usernameField.setBorder(BorderFactory.createLineBorder(primaryBlue, 1, true));
        gbc.gridx = 1;
        gbc.gridy = 1;
        panel.add(usernameField, gbc);

        // Password label
        passLabel = new JLabel("Password:");
        passLabel.setFont(fontSmall);
        passLabel.setForeground(Color.BLACK);
        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(passLabel, gbc);

        // Password field
        passwordField = new JPasswordField(15);
        passwordField.setEditable(true);
        passwordField.setFont(fontSmall);
        passwordField.setBackground(accentGray);
        passwordField.setBorder(BorderFactory.createLineBorder(primaryBlue, 1, true));
        gbc.gridx = 1;
        gbc.gridy = 2;
        panel.add(passwordField, gbc);

        // Login button
        loginButton = new JButton("Login");
        loginButton.setFont(fontMain);
        loginButton.setBackground(primaryBlue);
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);
        loginButton.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        loginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        panel.add(loginButton, gbc);

        // Clear button
        clearButton = new JButton("Clear");
        clearButton.setFont(fontSmall);
        clearButton.setBackground(new Color(220, 53, 69));
        clearButton.setForeground(Color.WHITE);
        clearButton.setFocusPainted(false);
        clearButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        panel.add(clearButton, gbc);

        // Footer
        footerLabel = new JLabel("© 2025 Indian Railway Booking System", SwingConstants.CENTER);
        footerLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        footerLabel.setForeground(Color.GRAY);
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        panel.add(footerLabel, gbc);

        add(panel);

        // Button actions
        loginButton.addActionListener(e -> authenticateUser());
        clearButton.addActionListener(e -> {
            usernameField.setText("");
            passwordField.setText("");
        });

        // ✅ Add ENTER key support
        getRootPane().setDefaultButton(loginButton);
    }

    private void authenticateUser() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both username and password.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT full_name, role FROM users WHERE username=? AND password=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String fullName = rs.getString("full_name");
                String role = rs.getString("role");

                JOptionPane.showMessageDialog(this, "Login successful as " + role + "!", "Success", JOptionPane.INFORMATION_MESSAGE);
                dispose();

                if (role.equalsIgnoreCase("admin")) {
                    new AdminDashboardAdvanced(fullName).setVisible(true);
                } else {
                    new UserDashboardAdvanced(username).setVisible(true);
                }
            } else {
                JOptionPane.showMessageDialog(this, "Invalid username or password.", "Login Failed", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error connecting to database:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new UnifiedLogin().setVisible(true));
    }
}
