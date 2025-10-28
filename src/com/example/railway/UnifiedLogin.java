package com.example.railway;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import javax.imageio.ImageIO;
import java.sql.*;

public class UnifiedLogin extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton, signUpButton;
    private Image backgroundImage;

    public UnifiedLogin() {
        // Frame setup with NORMAL decorations
        setTitle("Railway Ticket Booking - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);
        setResizable(false);

        // Load background image
        try {
            backgroundImage = ImageIO.read(new File("src/com/example/railway/images/train_bg.png"));
        } catch (Exception e) {
            System.out.println("Background image not found. Using plain background.");
        }

        // Background panel with gradient overlay
        JPanel backgroundPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                if (backgroundImage != null) {
                    g2d.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
                    // Subtle dark overlay
                    g2d.setColor(new Color(0, 0, 0, 80));
                    g2d.fillRect(0, 0, getWidth(), getHeight());
                } else {
                    // Gradient fallback
                    GradientPaint gradient = new GradientPaint(
                            0, 0, new Color(41, 128, 185),
                            0, getHeight(), new Color(52, 152, 219)
                    );
                    g2d.setPaint(gradient);
                    g2d.fillRect(0, 0, getWidth(), getHeight());
                }
            }
        };
        backgroundPanel.setLayout(new GridBagLayout());

        // Modern login card
        JPanel loginCard = new JPanel();
        loginCard.setLayout(new BoxLayout(loginCard, BoxLayout.Y_AXIS));
        loginCard.setBackground(new Color(255, 255, 255, 250));
        loginCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(189, 195, 199), 1),
                BorderFactory.createEmptyBorder(40, 50, 40, 50)
        ));
        loginCard.setPreferredSize(new Dimension(450, 520));

        // Theme colors & fonts
        Color primaryBlue = new Color(41, 128, 185);
        Color successGreen = new Color(46, 204, 113);
        Font titleFont = new Font("Segoe UI", Font.BOLD, 28);
        Font subtitleFont = new Font("Segoe UI", Font.PLAIN, 13);
        Font labelFont = new Font("Segoe UI", Font.BOLD, 12);
        Font inputFont = new Font("Segoe UI", Font.PLAIN, 14);
        Font buttonFont = new Font("Segoe UI", Font.BOLD, 14);

        // Icon/Logo
        JLabel iconLabel = new JLabel("🚂", SwingConstants.CENTER);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 45));
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginCard.add(iconLabel);
        loginCard.add(Box.createVerticalStrut(15));

        // Title
        JLabel titleLabel = new JLabel("Welcome Back");
        titleLabel.setFont(titleFont);
        titleLabel.setForeground(primaryBlue);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginCard.add(titleLabel);
        loginCard.add(Box.createVerticalStrut(8));

        // Subtitle
        JLabel subtitleLabel = new JLabel("Login to access your railway bookings");
        subtitleLabel.setFont(subtitleFont);
        subtitleLabel.setForeground(new Color(127, 140, 141));
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginCard.add(subtitleLabel);
        loginCard.add(Box.createVerticalStrut(30));

        // Username section
        JPanel usernamePanel = new JPanel();
        usernamePanel.setLayout(new BoxLayout(usernamePanel, BoxLayout.Y_AXIS));
        usernamePanel.setOpaque(false);
        usernamePanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel userLabel = new JLabel("USERNAME");
        userLabel.setFont(labelFont);
        userLabel.setForeground(new Color(52, 73, 94));
        userLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        usernamePanel.add(userLabel);
        usernamePanel.add(Box.createVerticalStrut(8));

        usernameField = new JTextField();
        usernameField.setFont(inputFont);
        usernameField.setMaximumSize(new Dimension(350, 45));
        usernameField.setPreferredSize(new Dimension(350, 45));
        usernameField.setBackground(new Color(250, 250, 250));
        usernameField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(189, 195, 199), 1),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        usernameField.setAlignmentX(Component.LEFT_ALIGNMENT);
        usernamePanel.add(usernameField);

        loginCard.add(usernamePanel);
        loginCard.add(Box.createVerticalStrut(18));

        // Password section
        JPanel passwordPanel = new JPanel();
        passwordPanel.setLayout(new BoxLayout(passwordPanel, BoxLayout.Y_AXIS));
        passwordPanel.setOpaque(false);
        passwordPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel passLabel = new JLabel("PASSWORD");
        passLabel.setFont(labelFont);
        passLabel.setForeground(new Color(52, 73, 94));
        passLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        passwordPanel.add(passLabel);
        passwordPanel.add(Box.createVerticalStrut(8));

        passwordField = new JPasswordField();
        passwordField.setFont(inputFont);
        passwordField.setMaximumSize(new Dimension(350, 45));
        passwordField.setPreferredSize(new Dimension(350, 45));
        passwordField.setBackground(new Color(250, 250, 250));
        passwordField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(189, 195, 199), 1),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        passwordField.setEchoChar('●');
        passwordField.setAlignmentX(Component.LEFT_ALIGNMENT);
        passwordPanel.add(passwordField);

        loginCard.add(passwordPanel);
        loginCard.add(Box.createVerticalStrut(25));

        // Login button
        loginButton = new JButton("LOGIN");
        loginButton.setFont(buttonFont);
        loginButton.setBackground(primaryBlue);
        loginButton.setForeground(Color.WHITE);
        loginButton.setOpaque(true);
        loginButton.setContentAreaFilled(true);
        loginButton.setBorderPainted(false);
        loginButton.setFocusPainted(false);
        loginButton.setMaximumSize(new Dimension(350, 48));
        loginButton.setPreferredSize(new Dimension(350, 48));
        loginButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        loginButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                loginButton.setBackground(new Color(52, 152, 219));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                loginButton.setBackground(primaryBlue);
            }
        });

        loginCard.add(loginButton);
        loginCard.add(Box.createVerticalStrut(15));

        // OR divider
        JPanel dividerPanel = new JPanel(new BorderLayout(10, 0));
        dividerPanel.setOpaque(false);
        dividerPanel.setMaximumSize(new Dimension(350, 20));
        dividerPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JSeparator leftLine = new JSeparator();
        leftLine.setForeground(new Color(189, 195, 199));
        JLabel orLabel = new JLabel("OR");
        orLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        orLabel.setForeground(new Color(149, 165, 166));
        JSeparator rightLine = new JSeparator();
        rightLine.setForeground(new Color(189, 195, 199));

        dividerPanel.add(leftLine, BorderLayout.WEST);
        dividerPanel.add(orLabel, BorderLayout.CENTER);
        dividerPanel.add(rightLine, BorderLayout.EAST);

        loginCard.add(dividerPanel);
        loginCard.add(Box.createVerticalStrut(15));

        // Sign Up button
        signUpButton = new JButton("CREATE NEW ACCOUNT");
        signUpButton.setFont(buttonFont);
        signUpButton.setBackground(successGreen);
        signUpButton.setForeground(Color.WHITE);
        signUpButton.setOpaque(true);
        signUpButton.setContentAreaFilled(true);
        signUpButton.setBorderPainted(false);
        signUpButton.setFocusPainted(false);
        signUpButton.setMaximumSize(new Dimension(350, 48));
        signUpButton.setPreferredSize(new Dimension(350, 48));
        signUpButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        signUpButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        signUpButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                signUpButton.setBackground(new Color(39, 174, 96));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                signUpButton.setBackground(successGreen);
            }
        });

        loginCard.add(signUpButton);
        loginCard.add(Box.createVerticalStrut(20));

        // Footer
        JLabel footerLabel = new JLabel("© 2025 Indian Railway Booking System");
        footerLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        footerLabel.setForeground(new Color(149, 165, 166));
        footerLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginCard.add(footerLabel);

        // Add card to background
        backgroundPanel.add(loginCard);
        add(backgroundPanel);

        // Button actions
        loginButton.addActionListener(e -> authenticateUser());
        signUpButton.addActionListener(e -> showSignUpDialog());

        // ENTER key support
        getRootPane().setDefaultButton(loginButton);

        // Focus effects
        addFocusEffects(usernameField, primaryBlue);
        addFocusEffects(passwordField, primaryBlue);
    }

    private void addFocusEffects(JTextField field, Color color) {
        field.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                field.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(color, 2),
                        BorderFactory.createEmptyBorder(9, 14, 9, 14)
                ));
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                field.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(189, 195, 199), 1),
                        BorderFactory.createEmptyBorder(10, 15, 10, 15)
                ));
            }
        });
    }

    private void authenticateUser() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both username and password.", "Input Required", JOptionPane.WARNING_MESSAGE);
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

                JOptionPane.showMessageDialog(this, "Welcome " + fullName + "!", "Login Successful", JOptionPane.INFORMATION_MESSAGE);
                dispose();

                if (role.equalsIgnoreCase("admin")) {
                    new AdminDashboardAdvanced(fullName).setVisible(true);
                } else {
                    new UserDashboardAdvanced(username).setVisible(true);
                }
            } else {
                JOptionPane.showMessageDialog(this, "Invalid username or password.", "Authentication Failed", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error connecting to database:\n" + ex.getMessage(), "Connection Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showSignUpDialog() {
        JDialog signUpDialog = new JDialog(this, "Create New Account", true);
        signUpDialog.setSize(500, 480);
        signUpDialog.setLocationRelativeTo(this);
        signUpDialog.setResizable(false);

        JPanel dialogPanel = new JPanel(new GridBagLayout());
        dialogPanel.setBackground(Color.WHITE);
        dialogPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Title
        JLabel titleLabel = new JLabel("Create Your Account", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(new Color(41, 128, 185));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        dialogPanel.add(titleLabel, gbc);

        Font labelFont = new Font("Segoe UI", Font.BOLD, 11);
        Font inputFont = new Font("Segoe UI", Font.PLAIN, 13);

        // Username
        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        JLabel usernameLabel = new JLabel("USERNAME");
        usernameLabel.setFont(labelFont);
        dialogPanel.add(usernameLabel, gbc);

        gbc.gridx = 1;
        JTextField signUpUsernameField = new JTextField(18);
        signUpUsernameField.setFont(inputFont);
        signUpUsernameField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(189, 195, 199), 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        dialogPanel.add(signUpUsernameField, gbc);

        // Full Name
        gbc.gridy = 2;
        gbc.gridx = 0;
        JLabel fullNameLabel = new JLabel("FULL NAME");
        fullNameLabel.setFont(labelFont);
        dialogPanel.add(fullNameLabel, gbc);

        gbc.gridx = 1;
        JTextField fullNameField = new JTextField(18);
        fullNameField.setFont(inputFont);
        fullNameField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(189, 195, 199), 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        dialogPanel.add(fullNameField, gbc);

        // Password
        gbc.gridy = 3;
        gbc.gridx = 0;
        JLabel passwordLabel = new JLabel("PASSWORD");
        passwordLabel.setFont(labelFont);
        dialogPanel.add(passwordLabel, gbc);

        gbc.gridx = 1;
        JPasswordField signUpPasswordField = new JPasswordField(18);
        signUpPasswordField.setFont(inputFont);
        signUpPasswordField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(189, 195, 199), 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        dialogPanel.add(signUpPasswordField, gbc);

        // Confirm Password
        gbc.gridy = 4;
        gbc.gridx = 0;
        JLabel confirmPasswordLabel = new JLabel("CONFIRM PASSWORD");
        confirmPasswordLabel.setFont(labelFont);
        dialogPanel.add(confirmPasswordLabel, gbc);

        gbc.gridx = 1;
        JPasswordField confirmPasswordField = new JPasswordField(18);
        confirmPasswordField.setFont(inputFont);
        confirmPasswordField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(189, 195, 199), 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        dialogPanel.add(confirmPasswordField, gbc);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        buttonPanel.setOpaque(false);

        JButton registerButton = new JButton("REGISTER");
        registerButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        registerButton.setBackground(new Color(46, 204, 113));
        registerButton.setForeground(Color.WHITE);
        registerButton.setOpaque(true);
        registerButton.setContentAreaFilled(true);
        registerButton.setBorderPainted(false);
        registerButton.setFocusPainted(false);
        registerButton.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));
        registerButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JButton cancelButton = new JButton("CANCEL");
        cancelButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        cancelButton.setBackground(new Color(231, 76, 60));
        cancelButton.setForeground(Color.WHITE);
        cancelButton.setOpaque(true);
        cancelButton.setContentAreaFilled(true);
        cancelButton.setBorderPainted(false);
        cancelButton.setFocusPainted(false);
        cancelButton.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));
        cancelButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        buttonPanel.add(registerButton);
        buttonPanel.add(cancelButton);

        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(20, 10, 10, 10);
        dialogPanel.add(buttonPanel, gbc);

        signUpDialog.add(dialogPanel);

        // Register action
        registerButton.addActionListener(e -> {
            String username = signUpUsernameField.getText().trim();
            String fullName = fullNameField.getText().trim();
            String password = new String(signUpPasswordField.getPassword()).trim();
            String confirmPassword = new String(confirmPasswordField.getPassword()).trim();

            if (username.isEmpty() || fullName.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                JOptionPane.showMessageDialog(signUpDialog, "All fields are required!", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (username.length() < 3) {
                JOptionPane.showMessageDialog(signUpDialog, "Username must be at least 3 characters long!", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (password.length() < 4) {
                JOptionPane.showMessageDialog(signUpDialog, "Password must be at least 4 characters long!", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (!password.equals(confirmPassword)) {
                JOptionPane.showMessageDialog(signUpDialog, "Passwords do not match!", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try (Connection conn = DBConnection.getConnection()) {
                String sql = "INSERT INTO users (username, full_name, password, role) VALUES (?, ?, ?, 'user')";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setString(1, username);
                ps.setString(2, fullName);
                ps.setString(3, password);
                ps.executeUpdate();

                JOptionPane.showMessageDialog(signUpDialog, "Account created successfully!\nYou can now login with your credentials.", "Success", JOptionPane.INFORMATION_MESSAGE);
                signUpDialog.dispose();

                usernameField.setText(username);
                passwordField.requestFocus();

            } catch (SQLIntegrityConstraintViolationException ex) {
                JOptionPane.showMessageDialog(signUpDialog, "Username already exists! Please choose a different username.", "Registration Failed", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(signUpDialog, "Error creating account:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelButton.addActionListener(e -> signUpDialog.dispose());

        signUpDialog.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new UnifiedLogin().setVisible(true));
    }
}
