package main.agrichain.services;

import main.agrichain.dao.DatabaseConnection;
import main.agrichain.models.Farmer;
import main.agrichain.exceptions.InvalidQuantityException;
import java.sql.*;
import java.util.Scanner;

public class FarmerService {
    private Connection conn;
    private Farmer currentFarmer;
    private Scanner scanner;
    
    public FarmerService() {
        this.conn = DatabaseConnection.getConnection();
        this.scanner = new Scanner(System.in);
    }
    
    // Register new farmer
    public void register() {
        try {
            System.out.print("Enter username: ");
            String username = scanner.nextLine();
            System.out.print("Enter password: ");
            String password = scanner.nextLine();
            System.out.print("Enter location: ");
            String location = scanner.nextLine();
            
            String sql = "INSERT INTO users (username, password, user_type, extra_info) VALUES (?, ?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            pstmt.setString(3, "farmer");
            pstmt.setString(4, location);
            
            int result = pstmt.executeUpdate();
            if (result > 0) {
                System.out.println("Farmer registered successfully!");
            }
            pstmt.close();
        } catch (SQLException e) {
            System.out.println("Registration failed! Username might already exist.");
        }
    }
    
    // Login farmer
    public boolean login() {
        try {
            System.out.print("Enter username: ");
            String username = scanner.nextLine();
            System.out.print("Enter password: ");
            String password = scanner.nextLine();
            
            String sql = "SELECT * FROM users WHERE username = ? AND password = ? AND user_type = 'farmer'";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                currentFarmer = new Farmer(username, password, rs.getString("extra_info"));
                currentFarmer.setUserId(rs.getInt("user_id"));
                System.out.println("Login successful! Welcome " + username);
                rs.close();
                pstmt.close();
                return true;
            } else {
                System.out.println("Invalid credentials!");
                rs.close();
                pstmt.close();
                return false;
            }
        } catch (SQLException e) {
            System.out.println("Login error!");
            e.printStackTrace();
            return false;
        }
    }
    
    // Add crop
    public void addCrop() {
        try {
            System.out.print("Enter crop name: ");
            String cropName = scanner.nextLine();
            System.out.print("Enter quantity (kg): ");
            double quantity = scanner.nextDouble();
            System.out.print("Enter price per kg: ");
            double price = scanner.nextDouble();
            scanner.nextLine(); // consume newline
            
            // Custom exception handling
            if (quantity <= 0) {
                throw new InvalidQuantityException("Quantity must be greater than zero!");
            }
            
            String sql = "INSERT INTO crops (farmer_id, crop_name, quantity, price) VALUES (?, ?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, currentFarmer.getUserId());
            pstmt.setString(2, cropName);
            pstmt.setDouble(3, quantity);
            pstmt.setDouble(4, price);
            
            int result = pstmt.executeUpdate();
            if (result > 0) {
                System.out.println("Crop added successfully!");
            }
            pstmt.close();
        } catch (InvalidQuantityException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Error adding crop!");
            e.printStackTrace();
        } catch (Exception e) {
            System.out.println("Invalid input! Please enter correct values.");
            scanner.nextLine(); // clear buffer
        }
    }
    
    // View farmer's crops
    public void viewMyCrops() {
        try {
            String sql = "SELECT * FROM crops WHERE farmer_id = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, currentFarmer.getUserId());
            
            ResultSet rs = pstmt.executeQuery();
            System.out.println("\nYour Crops: ");
            System.out.printf("%-5s %-15s %-10s %-10s%n", "ID", "Crop Name", "Quantity", "Price/kg");
            
            boolean hasData = false;
            while (rs.next()) {
                hasData = true;
                System.out.printf("%-5d %-15s %-10.2f %-10.2f%n",
                    rs.getInt("crop_id"),
                    rs.getString("crop_name"),
                    rs.getDouble("quantity"),
                    rs.getDouble("price"));
            }
            
            if (!hasData) {
                System.out.println("No crops found!");
            }
            
            rs.close();
            pstmt.close();
        } catch (SQLException e) {
            System.out.println("Error fetching crops!");
            e.printStackTrace();
        }
    }
    
    // Update crop stock
    public void updateCropStock() {
        try {
            viewMyCrops();
            System.out.print("\nEnter crop ID to update: ");
            int cropId = scanner.nextInt();
            System.out.print("Enter new quantity: ");
            double newQuantity = scanner.nextDouble();
            scanner.nextLine();
            
            if (newQuantity < 0) {
                throw new InvalidQuantityException("Quantity cannot be negative!");
            }
            
            String sql = "UPDATE crops SET quantity = ? WHERE crop_id = ? AND farmer_id = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setDouble(1, newQuantity);
            pstmt.setInt(2, cropId);
            pstmt.setInt(3, currentFarmer.getUserId());
            
            int result = pstmt.executeUpdate();
            if (result > 0) {
                System.out.println("Crop stock updated successfully!");
            } else {
                System.out.println("Crop not found or you don't have permission!");
            }
            pstmt.close();
        } catch (InvalidQuantityException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Error updating crop!");
            e.printStackTrace();
        } catch (Exception e) {
            System.out.println("Invalid input!");
            scanner.nextLine();
        }
    }
    
    // Delete crop
    public void deleteCrop() {
        try {
            viewMyCrops();
            System.out.print("\nEnter crop ID to delete: ");
            int cropId = scanner.nextInt();
            scanner.nextLine();
            
            String sql = "DELETE FROM crops WHERE crop_id = ? AND farmer_id = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, cropId);
            pstmt.setInt(2, currentFarmer.getUserId());
            
            int result = pstmt.executeUpdate();
            if (result > 0) {
                System.out.println("Crop deleted successfully!");
            } else {
                System.out.println("Crop not found or you don't have permission!");
            }
            pstmt.close();
        } catch (SQLException e) {
            System.out.println("Error deleting crop!");
            e.printStackTrace();
        } catch (Exception e) {
            System.out.println("Invalid input!");
            scanner.nextLine();
        }
    }
    
    // Farmer menu
    public void showMenu() {
        boolean running = true;
        while (running) {
            currentFarmer.displayMenu(); // polymorphism
            try {
                int choice = scanner.nextInt();
                scanner.nextLine();
                
                switch (choice) {
                    case 1:
                        addCrop();
                        break;
                    case 2:
                        viewMyCrops();
                        break;
                    case 3:
                        updateCropStock();
                        break;
                    case 4:
                        deleteCrop();
                        break;
                    case 5:
                        currentFarmer.logout();
                        running = false;
                        break;
                    default:
                        System.out.println("Invalid choice!");
                }
            } catch (Exception e) {
                System.out.println("Invalid input! Please enter a number.");
                scanner.nextLine();
            }
        }
    }
}