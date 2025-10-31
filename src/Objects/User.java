package Objects;

public class User {
    private String userName;
    private String userPassword;

    public User(String userName, String userPassword) {
        this.userName = userName;
        this.userPassword = userPassword;
    }

    // Getters
    public String getUserName() {
        return userName;
    }
    public String getUserPassword() {
        return userPassword;
    }

    // Setters
    public void setUserName(String userName) {
        this.userName = userName;
    }
    public void setUserPassword(String userPassword) {
        this.userPassword = userPassword;
    }
}