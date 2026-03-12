package main.agrichain;

import main.agrichain.services.FarmerService;
import main.agrichain.services.BuyerService;
import main.agrichain.dao.DatabaseConnection;
import java.util.Scanner;

public class Main {
    
    // Static variable - shared across all instances
    private static Scanner scanner = new Scanner(System.in);
    
    public static void main(String[] args) {
        System.out.println(" AGRO CHAIN MANAGEMENT SYSTEM");

        
        // Initialize database connection
        DatabaseConnection.getConnection();
        
        boolean running = true;
        
        while (running) {
            try {
                displayMainMenu();
                int choice = scanner.nextInt();
                scanner.nextLine(); // consume newline
                
                // Switch case for menu handling
                switch (choice) {
                    case 1:
                        handleFarmer();
                        break;
                    case 2:
                        handleBuyer();
                        break;
                    case 3:
                        System.out.println("Thank you for using Agro Chain System!");
                        running = false;
                        break;
                    default:
                        System.out.println("Invalid choice! Please try again.");
                }
            } catch (Exception e) {
                System.out.println("Invalid input! Please enter a valid number.");
                scanner.nextLine(); // clear buffer
            }
        }
 
        
        // Close database connection
        DatabaseConnection.closeConnection();
        scanner.close();
    }
    
    // Method to display main menu
    public static void displayMainMenu() {
        System.out.println("\nMain Menu: ");
        System.out.println("1. Farmer Login/Register");
        System.out.println("2. Buyer Login/Register");
        System.out.println("3. Exit");
        System.out.print("Enter your choice: ");
    }
    
    // Method overloading - handling farmer operations
    public static void handleFarmer() {
        FarmerService farmerService = new FarmerService();
        
        System.out.println("\nFarmer Portal: ");
        System.out.println("1. Login");
        System.out.println("2. Register");
        System.out.print("Enter choice: ");
        
        try {
            int choice = scanner.nextInt();
            scanner.nextLine();
            
            if (choice == 1) {
                if (farmerService.login()) {
                    farmerService.showMenu();
                }
            } else if (choice == 2) {
                farmerService.register();
            } else {
                System.out.println("Invalid choice!");
            }
        } catch (Exception e) {
            System.out.println("Invalid input!");
            scanner.nextLine();
        }
    }

    
    // Method overloading - handling buyer operations
    public static void handleBuyer() {
        BuyerService buyerService = new BuyerService();
        
        System.out.println("\nBuyer Portal: ");
        System.out.println("1. Login");
        System.out.println("2. Register");
        System.out.print("Enter choice: ");
        
        try {
            int choice = scanner.nextInt();
            scanner.nextLine();
            
            if (choice == 1) {
                if (buyerService.login()) {
                    buyerService.showMenu();
                }
            } else if (choice == 2) {
                buyerService.register();
            } else {
                System.out.println("Invalid choice!");
            }
        } catch (Exception e) {
            System.out.println("Invalid input!");
            scanner.nextLine();
        }
    }
}