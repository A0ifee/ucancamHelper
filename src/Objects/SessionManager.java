package Objects;

import Objects.MyProject;
import Objects.User;

import java.util.ArrayList;

public class SessionManager {
    private static User currentUser;
    private static MyProject currentProject;
    private static ArrayList<MyProject> allProjects;

    // Setters
    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    public static void setCurrentProject(MyProject project) {
        currentProject = project;
    }

    // Getters
    public static User getCurrentUser() {
        return currentUser;
    }

    public static MyProject getCurrentProject() {
        return currentProject;
    }

    public static ArrayList<MyProject> getAllProjects() {
        return allProjects;
    }

    //
    public static ArrayList<MyProject> getProjectsForCurrentUser() {
        ArrayList<MyProject> userProjects = new ArrayList<>();
        if (currentUser == null || allProjects == null) {
            return userProjects; // empty list
        }
        for (MyProject project : allProjects) {
            if (project != null && currentUser.getUserName().equals(project.getAuthor())) {
                userProjects.add(project);
            }
        }
        return userProjects;
    }

    public static int addProject(MyProject project) {
        if (allProjects == null) {
            allProjects = new ArrayList<>();
        }
        int i = 0;
        while (i < allProjects.size()) {
            MyProject existing = allProjects.get(i);

            // Compare by user first
            int userCompare = existing.getAuthor().compareToIgnoreCase(project.getAuthor());

            if (userCompare > 0) {
                break; // existing user is "greater" → insert before
            } else if (userCompare == 0) {
                // Same user → compare by project name
                int nameCompare = existing.getAuthor().compareToIgnoreCase(project.getAuthor());
                if (nameCompare > 0) {
                    break; // insert before
                }
            }
            i++;
        }
        allProjects.add(i, project); // insert at the found position
        return i; // return insertion index
    }
}