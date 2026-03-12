package main.agrichain.interfaces;

// Interface for login functionality
public interface Loginable {
    boolean login(String username, String password);
    void logout();
}