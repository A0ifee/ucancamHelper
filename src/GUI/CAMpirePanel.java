package GUI;

import Objects.MyProject;
import Objects.SessionManager;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.IOException;

public class CAMpirePanel extends JPanel {

    public CAMpirePanel(JPanel parentPanel) {
        //background
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        // Title
        JLabel titleLabel = new JLabel("CAMpire");
        titleLabel.setFont(new Font("Serif", Font.BOLD, 28));
        titleLabel.setForeground(new Color(18, 38, 120));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        add(Box.createVerticalStrut(100));
        add(titleLabel);
        add(Box.createVerticalStrut(50));

        // buttons
        JButton signUpButton = createStyledButton("Create a new account");
        signUpButton.addActionListener(e -> {
            CardLayout cl = (CardLayout) parentPanel.getLayout();
            cl.show(parentPanel, "signUp");
        });
        add(signUpButton);
        add(Box.createVerticalStrut(20));

        JButton loginButton = createStyledButton("Login");
        loginButton.addActionListener(e -> {
            CardLayout cl = (CardLayout) parentPanel.getLayout();
            cl.show(parentPanel, "login");
        });
        add(loginButton);
        add(Box.createVerticalStrut(20));

        JButton quickStartButton = createStyledButton("Quick Start");
        quickStartButton.addActionListener(e -> {
            SessionManager.setCurrentProject(new MyProject("unnamed", "anonymous", null, null));
            CardLayout cl = (CardLayout) parentPanel.getLayout();
            cl.show(parentPanel, "grid");

        });
        add(quickStartButton);
        add(Box.createVerticalStrut(20));

        JButton sampleButton = createStyledButton("Sample Video");
        sampleButton.addActionListener(e -> {
            try {
                File videoFile = new File("src/Constants/sample.mov"); // path to your video
                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().open(videoFile);
                }
            } catch (IOException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Could not open video.");
            }
        });
        add(sampleButton);
        add(Box.createVerticalStrut(20));

        JButton uploadButton = createStyledButton("Upload");
        signUpButton.addActionListener(e -> {
            CardLayout cl = (CardLayout) parentPanel.getLayout();
            //cl.show(parentPanel, "signin");
        });
        add(uploadButton);
        add(Box.createVerticalStrut(20));
    }

    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setMaximumSize(new Dimension(250, 40));
        button.setBackground(new Color(240, 240, 240));
        button.setForeground(Color.DARK_GRAY);
        button.setFocusPainted(false);
        return button;
    }
}
