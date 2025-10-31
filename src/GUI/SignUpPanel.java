package GUI;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class SignUpPanel extends JPanel {
    private final JTextField nameField;
    private final JPasswordField passwordField;
    private final JTextField emailField;

    public SignUpPanel(JPanel parentPanel) {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        // Title
        JLabel title = new JLabel("Sign Up");
        title.setFont(new Font("SansSerif", Font.BOLD, 32));
        title.setForeground(new Color(18, 38, 120));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(title);
        add(Box.createVerticalStrut(10));

        // Subtext with link
        JLabel subtext = new JLabel("<html>Already Registered? <a href=''>Log in here.</a></html>");
        subtext.setFont(new Font("SansSerif", Font.PLAIN, 14));
        subtext.setForeground(Color.GRAY);
        subtext.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        subtext.setAlignmentX(Component.CENTER_ALIGNMENT);
        subtext.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                resetFields();
                CardLayout cl = (CardLayout) parentPanel.getLayout();
                cl.show(parentPanel, "login");
            }
        });
        add(subtext);
        add(Box.createVerticalStrut(30));

        // Name input
        JLabel nameLabel = new JLabel("NAME");
        nameLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(nameLabel);
        add(Box.createVerticalStrut(5));

        nameField = new JTextField();
        nameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        nameField.setBackground(new Color(240, 240, 240));
        nameField.setHorizontalAlignment(SwingConstants.CENTER);
        add(nameField);
        add(Box.createVerticalStrut(20));

        // Password input
        JLabel passwordLabel = new JLabel("PASSWORD");
        passwordLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        passwordLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(passwordLabel);
        add(Box.createVerticalStrut(5));

        passwordField = new JPasswordField();
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        passwordField.setBackground(new Color(240, 240, 240));
        passwordField.setHorizontalAlignment(SwingConstants.CENTER);
        add(passwordField);
        add(Box.createVerticalStrut(20));

        // Email input
        JLabel emailLabel = new JLabel("EMAIL");
        emailLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        emailLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(emailLabel);
        add(Box.createVerticalStrut(5));

        emailField = new JTextField();
        emailField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        emailField.setBackground(new Color(240, 240, 240));
        emailField.setHorizontalAlignment(SwingConstants.CENTER);
        add(emailField);
        add(Box.createVerticalStrut(30));

        // Sign Up button
        JButton signUpButton = new JButton("Sign Up");
        signUpButton.setForeground(new Color(12, 28, 102));
        signUpButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        signUpButton.setFocusPainted(false);
        signUpButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        signUpButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        signUpButton.addActionListener(e -> {
            String username = nameField.getText().trim();
            String password = new String(passwordField.getPassword());
            String email = emailField.getText().trim();

            if (username.isEmpty() || password.isEmpty() || email.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all fields.");
                return;
            }

            if (addUser(username, password, email)) {
                JOptionPane.showMessageDialog(this, "Account created successfully!");
                resetFields();
                CardLayout cl = (CardLayout) parentPanel.getLayout();
                cl.show(parentPanel, "login");
            } else {
                JOptionPane.showMessageDialog(this, "Error: Username already exists.");
            }
        });
        add(signUpButton);
        add(Box.createVerticalStrut(10));

        // Back button
        JButton backButton = new JButton("Back");
        backButton.setForeground(new Color(12, 28, 102));
        backButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        backButton.setFocusPainted(false);
        backButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        backButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        backButton.addActionListener(e -> {
            resetFields();
            CardLayout cl = (CardLayout) parentPanel.getLayout();
            cl.show(parentPanel, "main");
        });
        add(backButton);
    }

    //add user to Users table in the database
    private boolean addUser(String username, String password, String email) {
        try (Connection conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/CAM_schema", "root", "test1234")) {
            // Check if user already exists
            try (PreparedStatement checkStmt = conn.prepareStatement("SELECT * FROM users WHERE userName = ?")) {
                checkStmt.setString(1, username);
                ResultSet rs = checkStmt.executeQuery();
                if (rs.next()) {
                    return false; // username already exists
                }
            }
            // Insert new user
            try (PreparedStatement insertStmt = conn.prepareStatement("INSERT INTO users (userName," +
                    " userPassword, userEmail) VALUES (?, ?, ?)")) {
                insertStmt.setString(1, username);
                insertStmt.setString(2, password);
                insertStmt.setString(3, email);
                insertStmt.executeUpdate();
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Reset input fields
    public void resetFields() {
        nameField.setText("");
        passwordField.setText("");
        emailField.setText("");
    }
}