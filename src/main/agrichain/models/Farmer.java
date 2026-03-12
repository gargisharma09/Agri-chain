package main.agrichain.models;

// Farmer class extends User - demonstrates inheritance
public class Farmer extends User {
    private String location;
    
    // Constructor overloading - second constructor
    public Farmer(String username, String password, String location) {
        super(username, password, "farmer");
        this.location = location;
    }
    
    public String getLocation() {
        return location;
    }
    
    public void setLocation(String location) {
        this.location = location;
    }
    
    // Implementing abstract method from User
    public void displayMenu() {
        System.out.println("\n Farmer Menu: ");
        System.out.println("1. Add Crop");
        System.out.println("2. View My Crops");
        System.out.println("3. Update Crop Stock");
        System.out.println("4. Delete Crop");
        System.out.println("5. Logout");
        System.out.print("Enter choice: ");
    }
    
    // Implementing login from Loginable interface
    public boolean login(String username, String password) {
        return this.username.equals(username) && this.password.equals(password);
    }
}

