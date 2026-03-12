package main.agrichain.models;


// Buyer class extends User - demonstrates inheritance
public class Buyer extends User {
    private String address;
    
    public Buyer(String username, String password, String address) {
        super(username, password, "buyer");
        this.address = address;
    }
    
    public String getAddress() {
        return address;
    }
    
    public void setAddress(String address) {
        this.address = address;
    }
    
    // Method overriding - polymorphism
    public void displayMenu() {
        System.out.println("\n Buyer Menu: ");
        System.out.println("1. View Available Crops");
        System.out.println("2. Buy Crop");
        System.out.println("3. View Purchase History");
        System.out.println("4. Logout");
        System.out.print("Enter choice: ");
    }
    
    public boolean login(String username, String password) {
        return this.username.equals(username) && this.password.equals(password);
    }
}
