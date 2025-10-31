package GUI;

import Objects.SessionManager;
import Objects.User;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class LoginPanel extends JPanel {
    private final JTextField nameField;
    private final JPasswordField passwordField;

    public LoginPanel(JPanel parentPanel) {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        // === Title ===
        JLabel title = new JLabel("Login");
        title.setFont(new Font("SansSerif", Font.BOLD, 32));
        title.setForeground(new Color(18, 38, 120));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(title);
        add(Box.createVerticalStrut(10));

        // === Subtext with link ===
        JLabel subtext = new JLabel("<html>New user? <a href=''>Create an account here.</a></html>");
        subtext.setFont(new Font("SansSerif", Font.PLAIN, 14));
        subtext.setForeground(Color.GRAY);
        subtext.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        subtext.setAlignmentX(Component.CENTER_ALIGNMENT);
        subtext.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                CardLayout cl = (CardLayout) parentPanel.getLayout();
                cl.show(parentPanel, "signUp");
            }
        });
        add(subtext);
        add(Box.createVerticalStrut(30));

        // === Username field ===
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

        // === Password field ===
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
        add(Box.createVerticalStrut(30));

        // === Login button ===
        JButton loginButton = new JButton("Login");
        loginButton.setForeground(new Color(12, 28, 102));
        loginButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        loginButton.setFocusPainted(false);
        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        loginButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        loginButton.addActionListener(e -> handleLogin(parentPanel));
        add(loginButton);
        add(Box.createVerticalStrut(10));

        // === Back button ===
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

    //Handle login attempt after login is clicked
    private void handleLogin(JPanel parentPanel) {
        //get username and password from text field
        String username = nameField.getText();
        String password = new String(passwordField.getPassword());
        //catch empty input
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both username and password.");
            return;
        }
        try (Connection conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/CAM_schema", "root", "test1234")) {
            String checkUserSql = "SELECT * FROM users WHERE userName = ?";
            try (PreparedStatement checkStmt = conn.prepareStatement(checkUserSql)) {
                checkStmt.setString(1, username);
                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (!rs.next()) {
                        //catch unexisting user
                        JOptionPane.showMessageDialog(this, "Error: User does not exist.");
                        resetFields();
                        return;
                    }
                    String storedPassword = rs.getString("userPassword");
                    if (!storedPassword.equals(password)) {
                        //catch incorrect password
                        JOptionPane.showMessageDialog(this, "Error: Incorrect password.");
                        resetFields();
                        return;
                    }
                }
            }

            //Login successful
            User user = new User(username, password);
            SessionManager.setCurrentUser(user);
            resetFields();

            CatalogPanel catalog = new CatalogPanel(parentPanel);
            parentPanel.add(catalog, "Catalog");

            CardLayout cl = (CardLayout) parentPanel.getLayout();
            cl.show(parentPanel, "Catalog");

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
        }
    }

    /**
     * Reset login fields
     */
    public void resetFields() {
        nameField.setText("");
        passwordField.setText("");
    }
}