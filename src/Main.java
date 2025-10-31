import GUI.*;
import Objects.MyProject;
import Objects.User;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class Main {
    public static void main(String[] args) {

        try {
            Connection connection = DriverManager.getConnection(
                    "jdbc:mysql://127.0.0.1:3306/CAM_schema", "root", "test1234"
            );
            Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery("SELECT * FROM users");

            while (resultSet.next()) {
                System.out.println(resultSet.getString("userName"));
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("CAMpire");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(2400, 1200);
            frame.setLocationRelativeTo(null);

            JPanel cardPanel = new JPanel(new CardLayout());

            CAMpirePanel welcomePanel = new CAMpirePanel(cardPanel);
            LoginPanel loginPanel = new LoginPanel(cardPanel);
            SignUpPanel signinPanel = new SignUpPanel(cardPanel);
            DrawingPanelContainer drawingPanel = new DrawingPanelContainer(cardPanel);
            CatalogPanel catalogPanel = new CatalogPanel(cardPanel);

            cardPanel.add(welcomePanel, "main");
            cardPanel.add(loginPanel, "login");
            cardPanel.add(signinPanel, "signUp");
            cardPanel.add(drawingPanel, "grid");
            cardPanel.add(catalogPanel, "Catalog");


            frame.setContentPane(cardPanel);
            frame.setVisible(true);
        });

    }
}