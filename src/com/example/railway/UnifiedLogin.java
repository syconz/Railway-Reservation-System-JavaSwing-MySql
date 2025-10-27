package com.example.railway;

import javax.swing.*;
import java.awt.*;
import java.awt.image.*;
import java.io.File;
import javax.imageio.ImageIO;
import java.sql.*;

public class UnifiedLogin extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton, clearButton;
    private JLabel titleLabel, footerLabel, userLabel, passLabel;
    private Image backgroundImage;

    public UnifiedLogin() {
        // Frame setup
        setTitle("Railway Ticket Booking - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 500);
        setLocationRelativeTo(null);
        setResizable(false);

        // Load background image (change path if needed)
        try {
            backgroundImage = ImageIO.read(new File("src/com/example/railway/images/train_bg.png"));
        } catch (Exception e) {
            System.out.println("Background image not found. Using plain background.");
        }

        // Background panel with image
        JPanel backgroundPanel = new JPanel() {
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
        backgroundPanel.setLayout(new GridBagLayout());

        // Frosted glass-style panel
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(255, 255, 255, 190)); // Semi-transparent white
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(70, 130, 180), 2),
                BorderFactory.createEmptyBorder(20, 30, 20, 30)
        ));

        // Theme colors & fonts
        Color primaryBlue = new Color(70, 130, 180);
        Color accentGray = new Color(245, 245, 245);
        Font fontMain = new Font("SansSerif", Font.BOLD, 20);
        Font fontSmall = new Font("SansSerif", Font.PLAIN, 16);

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
        usernameField.setBackground(new Color(255, 255, 255, 230));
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
        passwordField.setBackground(new Color(255, 255, 255, 230));
        passwordField.setBorder(BorderFactory.createLineBorder(primaryBlue, 1, true));
        gbc.gridx = 1;
        gbc.gridy = 2;
        panel.add(passwordField, gbc);

        // Login button - ENHANCED VISIBILITY
        loginButton = new JButton("Login");
        loginButton.setFont(fontMain);
        loginButton.setBackground(primaryBlue);
        loginButton.setForeground(Color.WHITE);
        loginButton.setOpaque(true); // ADDED for visibility
        loginButton.setContentAreaFilled(true); // ADDED for visibility
        loginButton.setBorderPainted(true); // ADDED for visibility
        loginButton.setFocusPainted(false);
        loginButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(50, 100, 150), 2),
                BorderFactory.createEmptyBorder(10, 16, 10, 16)
        ));
        loginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Add hover effect for login button
        loginButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                loginButton.setBackground(new Color(41, 128, 185));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                loginButton.setBackground(primaryBlue);
            }
        });

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        panel.add(loginButton, gbc);

        // Clear button - ENHANCED VISIBILITY
        clearButton = new JButton("Clear");
        clearButton.setFont(fontSmall);
        clearButton.setBackground(new Color(220, 53, 69));
        clearButton.setForeground(Color.WHITE);
        clearButton.setOpaque(true); // ADDED for visibility
        clearButton.setContentAreaFilled(true); // ADDED for visibility
        clearButton.setBorderPainted(true); // ADDED for visibility
        clearButton.setFocusPainted(false);
        clearButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(180, 40, 55), 2),
                BorderFactory.createEmptyBorder(8, 16, 8, 16)
        ));
        clearButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Add hover effect for clear button
        clearButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                clearButton.setBackground(new Color(200, 35, 51));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                clearButton.setBackground(new Color(220, 53, 69));
            }
        });

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        panel.add(clearButton, gbc);

        // Footer
        footerLabel = new JLabel("© 2025 Indian Railway Booking System", SwingConstants.CENTER);
        footerLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        footerLabel.setForeground(Color.DARK_GRAY);
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        panel.add(footerLabel, gbc);

        // Add frosted panel to background
        backgroundPanel.add(panel);
        add(backgroundPanel);

        // Button actions
        loginButton.addActionListener(e -> authenticateUser());
        clearButton.addActionListener(e -> {
            usernameField.setText("");
            passwordField.setText("");
        });

        // ENTER key support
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
