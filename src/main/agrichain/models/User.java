package main.agrichain.models;
import main.agrichain.interfaces.Loginable;

// Abstract class representing common user properties
public abstract class User implements Loginable {
    protected int userId;
    protected String username;
    protected String password;
    protected String userType; // "farmer" or "buyer"
    
    // Constructor
    public User(String username , String password, String userType) {
        this.username = username;
        this.password = password;
        this.userType = userType;
    }
    
    // Getters and setters
    public int getUserId() {
        return userId;

    }

    public void setUserId(int userId) {
        this.userId = userId;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    public String getUserType() {
        return userType;
    }
    
    // Abstract method - must be implemented by child classes
    public abstract void displayMenu();
    
    // Common logout method
    public void logout() {
        System.out.println("Logged out successfully!");
    }
}

