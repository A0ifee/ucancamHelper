package GUI;

import Objects.MyProject;

import Objects.SessionManager;
import Objects.User;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.ArrayList;


public class CatalogPanel extends JPanel {
    private final JPanel mainContainer;
    private final JPanel projectListPanel = new JPanel();

    public CatalogPanel(JPanel mainContainer) {
        this.mainContainer = mainContainer;
        setLayout(new BorderLayout());

        User currentUser = SessionManager.getCurrentUser();
        if (currentUser == null) {
            add(new JLabel("No user logged in."), BorderLayout.CENTER);
            return;
        }

        JLabel title = new JLabel("Welcome, " + currentUser.getUserName());
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        add(title, BorderLayout.NORTH);

        projectListPanel.setLayout(new BoxLayout(projectListPanel, BoxLayout.Y_AXIS));
        JScrollPane scrollPane = new JScrollPane(projectListPanel);
        add(scrollPane, BorderLayout.CENTER);

        loadProjects(currentUser);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));

        JButton  backButton = new JButton("Back");
        backButton.addActionListener(e -> {
            CardLayout cl = (CardLayout) mainContainer.getLayout();
            cl.show(mainContainer, "main");
        });
        bottomPanel.add(backButton);

        JButton newProjectButton = new JButton("Create New Project");
        newProjectButton.addActionListener(this::createNewProject);

        JButton exportProjectButton = new JButton("Export Project");

        bottomPanel.add(newProjectButton);
        bottomPanel.add(exportProjectButton);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void loadProjects(User currentUser) {
        projectListPanel.removeAll();
        ArrayList<MyProject> projects = SessionManager.getProjectsForCurrentUser();
        for (MyProject project : projects) {
            JButton projectButton = new JButton(project.getProjectName());
            projectButton.setPreferredSize(new Dimension(400, 400));
            projectButton.setAlignmentX(Component.LEFT_ALIGNMENT);
            projectButton.addActionListener(e -> openProject(project));
            projectListPanel.add(projectButton);
            projectListPanel.add(Box.createVerticalStrut(5));
        }
        projectListPanel.revalidate();
        projectListPanel.repaint();
    }

    private void createNewProject(ActionEvent e) {
        String name = JOptionPane.showInputDialog(this, "Enter project name:");
        if (name != null && !name.trim().isEmpty()) {
            User user = SessionManager.getCurrentUser();
            MyProject newProject = new MyProject(name, user.getUserName(), null, null);
            SessionManager.addProject(newProject);
            openProject(newProject);
        }
    }

    private void openProject(MyProject project) {
        SessionManager.setCurrentProject(project);
        CardLayout cl = (CardLayout) mainContainer.getLayout();
        DrawingPanelContainer drawingPanel = new DrawingPanelContainer(mainContainer);
        mainContainer.add(drawingPanel, "grid");
        cl.show(mainContainer, "grid");
    }
}