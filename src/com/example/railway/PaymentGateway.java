package com.example.railway;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;

public class PaymentGateway extends JDialog {

    private boolean paymentSuccess = false;
    private String transactionId = null;
    private String paymentMethod = null;

    private BigDecimal amount;
    private JTextField cardNumberField, cvvField, upiIdField, accountNumberField;
    private JComboBox<String> expiryMonthBox, expiryYearBox, bankBox;
    private JRadioButton cardOption, upiOption, netBankingOption;
    private CardLayout paymentCardLayout;
    private JPanel paymentMethodsPanel;
    private JButton payButton;

    private Color primaryBlue = new Color(41, 128, 185);
    private Color successGreen = new Color(46, 204, 113);

    public PaymentGateway(Frame parent, BigDecimal amount, String trainName, int seats) {
        super(parent, "Payment Gateway", true);
        this.amount = amount;

        setSize(600, 650);
        setLocationRelativeTo(parent);
        setResizable(false);

        initUI(trainName, seats);
    }

    private void initUI(String trainName, int seats) {
        JPanel mainPanel = new JPanel(new BorderLayout(0, 15));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(primaryBlue);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JLabel titleLabel = new JLabel("💳 Complete Your Payment");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);

        JLabel amountLabel = new JLabel(String.format("₹%.2f", amount));
        amountLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        amountLabel.setForeground(Color.WHITE);

        headerPanel.add(titleLabel, BorderLayout.NORTH);
        headerPanel.add(amountLabel, BorderLayout.CENTER);

        // Booking details
        JPanel detailsPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        detailsPanel.setBackground(new Color(236, 240, 241));
        detailsPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel trainLabel = new JLabel("🚂 Train: " + trainName);
        trainLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JLabel seatsLabel = new JLabel("🎫 Seats: " + seats);
        seatsLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        detailsPanel.add(trainLabel);
        detailsPanel.add(seatsLabel);

        // Payment method selection
        JPanel methodPanel = new JPanel();
        methodPanel.setLayout(new BoxLayout(methodPanel, BoxLayout.Y_AXIS));
        methodPanel.setBackground(Color.WHITE);
        methodPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(189, 195, 199)),
                "Select Payment Method",
                0, 0,
                new Font("Segoe UI", Font.BOLD, 14),
                new Color(52, 73, 94)
        ));

        ButtonGroup methodGroup = new ButtonGroup();

        cardOption = createStyledRadioButton("💳 Credit/Debit Card");
        upiOption = createStyledRadioButton("📱 UPI");
        netBankingOption = createStyledRadioButton("🏦 Net Banking");

        methodGroup.add(cardOption);
        methodGroup.add(upiOption);
        methodGroup.add(netBankingOption);

        cardOption.setSelected(true);

        methodPanel.add(cardOption);
        methodPanel.add(Box.createVerticalStrut(8));
        methodPanel.add(upiOption);
        methodPanel.add(Box.createVerticalStrut(8));
        methodPanel.add(netBankingOption);

        // Payment details panel
        paymentCardLayout = new CardLayout();
        paymentMethodsPanel = new JPanel(paymentCardLayout);
        paymentMethodsPanel.setBackground(Color.WHITE);

        JPanel cardPanel = createCardPaymentPanel();
        JPanel upiPanel = createUPIPaymentPanel();
        JPanel netBankingPanel = createNetBankingPanel();

        paymentMethodsPanel.add(cardPanel, "CARD");
        paymentMethodsPanel.add(upiPanel, "UPI");
        paymentMethodsPanel.add(netBankingPanel, "NETBANKING");

        cardOption.addActionListener(e -> paymentCardLayout.show(paymentMethodsPanel, "CARD"));
        upiOption.addActionListener(e -> paymentCardLayout.show(paymentMethodsPanel, "UPI"));
        netBankingOption.addActionListener(e -> paymentCardLayout.show(paymentMethodsPanel, "NETBANKING"));

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setBackground(Color.WHITE);

        payButton = new JButton("PAY NOW");
        payButton.setFont(new Font("Segoe UI", Font.BOLD, 15));
        payButton.setBackground(successGreen);
        payButton.setForeground(Color.WHITE);
        payButton.setOpaque(true);
        payButton.setContentAreaFilled(true);
        payButton.setBorderPainted(false);
        payButton.setFocusPainted(false);
        payButton.setBorder(BorderFactory.createEmptyBorder(12, 40, 12, 40));
        payButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JButton cancelButton = new JButton("CANCEL");
        cancelButton.setFont(new Font("Segoe UI", Font.BOLD, 15));
        cancelButton.setBackground(new Color(231, 76, 60));
        cancelButton.setForeground(Color.WHITE);
        cancelButton.setOpaque(true);
        cancelButton.setContentAreaFilled(true);
        cancelButton.setBorderPainted(false);
        cancelButton.setFocusPainted(false);
        cancelButton.setBorder(BorderFactory.createEmptyBorder(12, 40, 12, 40));
        cancelButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        buttonPanel.add(payButton);
        buttonPanel.add(cancelButton);

        // Assemble
        JPanel centerPanel = new JPanel(new BorderLayout(0, 15));
        centerPanel.setBackground(Color.WHITE);
        centerPanel.add(detailsPanel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new BorderLayout(0, 15));
        formPanel.setBackground(Color.WHITE);
        formPanel.add(methodPanel, BorderLayout.NORTH);
        formPanel.add(paymentMethodsPanel, BorderLayout.CENTER);

        centerPanel.add(formPanel, BorderLayout.CENTER);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Button actions
        payButton.addActionListener(e -> processPayment());
        cancelButton.addActionListener(e -> {
            paymentSuccess = false;
            dispose();
        });

        // Set default button for Enter key
        getRootPane().setDefaultButton(payButton);

        add(mainPanel);
    }

    private JRadioButton createStyledRadioButton(String text) {
        JRadioButton rb = new JRadioButton(text);
        rb.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        rb.setBackground(Color.WHITE);
        rb.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return rb;
    }

    private JPanel createCardPaymentPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 5, 8, 5);

        Font labelFont = new Font("Segoe UI", Font.BOLD, 12);
        Font inputFont = new Font("Segoe UI", Font.PLAIN, 14);

        // Card Number
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        JLabel cardNumLabel = new JLabel("Card Number");
        cardNumLabel.setFont(labelFont);
        panel.add(cardNumLabel, gbc);

        gbc.gridy = 1;
        cardNumberField = new JTextField(20);
        cardNumberField.setFont(inputFont);
        cardNumberField.setPreferredSize(new Dimension(400, 40));
        cardNumberField.setBackground(Color.WHITE);
        cardNumberField.setForeground(Color.BLACK);
        cardNumberField.setOpaque(true);
        cardNumberField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(189, 195, 199), 2),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        cardNumberField.addActionListener(e -> payButton.doClick());
        panel.add(cardNumberField, gbc);

        // Expiry and CVV labels
        gbc.gridy = 2;
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.insets = new Insets(15, 5, 8, 5);
        JLabel expiryLabel = new JLabel("Expiry Date (MM/YY)");
        expiryLabel.setFont(labelFont);
        panel.add(expiryLabel, gbc);

        gbc.gridx = 1;
        JLabel cvvLabel = new JLabel("CVV (3 digits)");
        cvvLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        cvvLabel.setForeground(primaryBlue);
        panel.add(cvvLabel, gbc);

        // Expiry dropdowns
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.insets = new Insets(8, 5, 8, 5);
        JPanel expiryPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        expiryPanel.setBackground(Color.WHITE);

        expiryMonthBox = new JComboBox<>(new String[]{"01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12"});
        expiryMonthBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        expiryMonthBox.setPreferredSize(new Dimension(70, 40));

        expiryYearBox = new JComboBox<>(new String[]{"2025", "2026", "2027", "2028", "2029", "2030", "2031", "2032"});
        expiryYearBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        expiryYearBox.setPreferredSize(new Dimension(80, 40));

        JLabel slashLabel = new JLabel("/");
        slashLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));

        expiryPanel.add(expiryMonthBox);
        expiryPanel.add(slashLabel);
        expiryPanel.add(expiryYearBox);
        panel.add(expiryPanel, gbc);

        // CVV field - CLEAN WHITE BACKGROUND WITH BLUE BORDER
        gbc.gridx = 1;
        gbc.gridy = 3;
        JPanel cvvWrapper = new JPanel(new BorderLayout());
        cvvWrapper.setBackground(Color.WHITE);
        cvvWrapper.setBorder(BorderFactory.createLineBorder(primaryBlue, 2)); // Blue border

        cvvField = new JTextField();
        cvvField.setFont(new Font("Segoe UI", Font.BOLD, 20)); // Large, bold
        cvvField.setPreferredSize(new Dimension(110, 45));
        cvvField.setBackground(Color.WHITE); // Clean white background
        cvvField.setForeground(Color.BLACK); // Black text
        cvvField.setCaretColor(primaryBlue); // Blue cursor
        cvvField.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        cvvField.setHorizontalAlignment(JTextField.CENTER);
        cvvField.setOpaque(true);
        cvvField.addActionListener(e -> payButton.doClick());

        cvvWrapper.add(cvvField, BorderLayout.CENTER);
        panel.add(cvvWrapper, gbc);

        // Secure message
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(15, 5, 8, 5);
        JLabel secureLabel = new JLabel("🔒 Your payment is secure and encrypted");
        secureLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        secureLabel.setForeground(Color.GRAY);
        panel.add(secureLabel, gbc);

        return panel;
    }

    private JPanel createUPIPaymentPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 5, 8, 5);
        gbc.gridx = 0; gbc.gridy = 0;

        Font labelFont = new Font("Segoe UI", Font.BOLD, 12);
        Font inputFont = new Font("Segoe UI", Font.PLAIN, 14);

        JLabel upiLabel = new JLabel("UPI ID (e.g., name@upi)");
        upiLabel.setFont(labelFont);
        panel.add(upiLabel, gbc);

        gbc.gridy = 1;
        upiIdField = new JTextField();
        upiIdField.setFont(inputFont);
        upiIdField.setPreferredSize(new Dimension(400, 40));
        upiIdField.setBackground(Color.WHITE);
        upiIdField.setForeground(Color.BLACK);
        upiIdField.setOpaque(true);
        upiIdField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(189, 195, 199), 2),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        upiIdField.addActionListener(e -> payButton.doClick());
        panel.add(upiIdField, gbc);

        gbc.gridy = 2;
        JLabel infoLabel = new JLabel("<html><i>You will receive a notification on your UPI app</i></html>");
        infoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        infoLabel.setForeground(Color.GRAY);
        panel.add(infoLabel, gbc);

        return panel;
    }

    private JPanel createNetBankingPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 5, 8, 5);
        gbc.gridx = 0; gbc.gridy = 0;

        Font labelFont = new Font("Segoe UI", Font.BOLD, 12);
        Font inputFont = new Font("Segoe UI", Font.PLAIN, 14);

        JLabel bankLabel = new JLabel("Select Bank");
        bankLabel.setFont(labelFont);
        panel.add(bankLabel, gbc);

        gbc.gridy = 1;
        bankBox = new JComboBox<>(new String[]{
                "State Bank of India", "HDFC Bank", "ICICI Bank",
                "Axis Bank", "Punjab National Bank", "Bank of Baroda"
        });
        bankBox.setFont(inputFont);
        bankBox.setPreferredSize(new Dimension(400, 40));
        panel.add(bankBox, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(15, 5, 8, 5);
        JLabel accLabel = new JLabel("Account Number");
        accLabel.setFont(labelFont);
        panel.add(accLabel, gbc);

        gbc.gridy = 3;
        gbc.insets = new Insets(8, 5, 8, 5);
        accountNumberField = new JTextField();
        accountNumberField.setFont(inputFont);
        accountNumberField.setPreferredSize(new Dimension(400, 40));
        accountNumberField.setBackground(Color.WHITE);
        accountNumberField.setForeground(Color.BLACK);
        accountNumberField.setOpaque(true);
        accountNumberField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(189, 195, 199), 2),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        accountNumberField.addActionListener(e -> payButton.doClick());
        panel.add(accountNumberField, gbc);

        return panel;
    }

    private void processPayment() {
        if (cardOption.isSelected()) {
            if (!validateCardPayment()) return;
            paymentMethod = "Card";
        } else if (upiOption.isSelected()) {
            if (!validateUPIPayment()) return;
            paymentMethod = "UPI";
        } else if (netBankingOption.isSelected()) {
            if (!validateNetBankingPayment()) return;
            paymentMethod = "Net Banking";
        }

        transactionId = generateTransactionId();

        JOptionPane.showMessageDialog(this,
                "Processing payment...\nTransaction ID: " + transactionId,
                "Payment Processing",
                JOptionPane.INFORMATION_MESSAGE);

        paymentSuccess = true;

        JOptionPane.showMessageDialog(this,
                "Payment Successful!\nTransaction ID: " + transactionId,
                "Success",
                JOptionPane.INFORMATION_MESSAGE);

        dispose();
    }

    private boolean validateCardPayment() {
        String cardNum = cardNumberField.getText().trim();
        String cvv = cvvField.getText().trim();

        if (cardNum.isEmpty() || cardNum.length() < 16) {
            JOptionPane.showMessageDialog(this, "Please enter a valid 16-digit card number", "Invalid Input", JOptionPane.ERROR_MESSAGE);
            cardNumberField.requestFocus();
            return false;
        }

        if (cvv.isEmpty() || cvv.length() != 3) {
            JOptionPane.showMessageDialog(this, "Please enter a valid 3-digit CVV", "Invalid Input", JOptionPane.ERROR_MESSAGE);
            cvvField.requestFocus();
            return false;
        }

        return true;
    }

    private boolean validateUPIPayment() {
        String upiId = upiIdField.getText().trim();

        if (upiId.isEmpty() || !upiId.contains("@")) {
            JOptionPane.showMessageDialog(this, "Please enter a valid UPI ID", "Invalid Input", JOptionPane.ERROR_MESSAGE);
            upiIdField.requestFocus();
            return false;
        }

        return true;
    }

    private boolean validateNetBankingPayment() {
        String accNum = accountNumberField.getText().trim();

        if (accNum.isEmpty() || accNum.length() < 10) {
            JOptionPane.showMessageDialog(this, "Please enter a valid account number", "Invalid Input", JOptionPane.ERROR_MESSAGE);
            accountNumberField.requestFocus();
            return false;
        }

        return true;
    }

    private String generateTransactionId() {
        return "TXN" + System.currentTimeMillis() + ((int)(Math.random() * 1000));
    }

    public boolean isPaymentSuccessful() {
        return paymentSuccess;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }
}
