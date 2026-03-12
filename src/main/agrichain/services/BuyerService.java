package main.agrichain.services;

import main.agrichain.dao.DatabaseConnection;
import main.agrichain.models.Buyer;
import main.agrichain.exceptions.InvalidQuantityException;
import main.agrichain.utils.FileHandling;
import java.sql.*;
import java.util.Scanner;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class BuyerService {
    private Connection conn;
    private Buyer currentBuyer;
    private Scanner scanner;
    
    public BuyerService() {
        this.conn = DatabaseConnection.getConnection();
        this.scanner = new Scanner(System.in);
        FileHandling.createFile();
    }
    
    // Register new buyer
    public void register() {
        try {
            System.out.print("Enter username: ");
            String username = scanner.nextLine();
            System.out.print("Enter password: ");
            String password = scanner.nextLine();
            System.out.print("Enter address: ");
            String address = scanner.nextLine();
            
            String sql = "INSERT INTO users (username, password, user_type, extra_info) VALUES (?, ?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            pstmt.setString(3, "buyer");
            pstmt.setString(4, address);
            
            int result = pstmt.executeUpdate();
            if (result > 0) {
                System.out.println("Buyer registered successfully!");
            }
            pstmt.close();
        } catch (SQLException e) {
            System.out.println("Registration failed! Username might already exist.");
        }
    }
    
    // Login buyer
    public boolean login() {
        try {
            System.out.print("Enter username: ");
            String username = scanner.nextLine();
            System.out.print("Enter password: ");
            String password = scanner.nextLine();
            
            String sql = "SELECT * FROM users WHERE username = ? AND password = ? AND user_type = 'buyer'";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                currentBuyer = new Buyer(username, password, rs.getString("extra_info"));
                currentBuyer.setUserId(rs.getInt("user_id"));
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
    
    // View all available crops
    public void viewAvailableCrops() {
        try {
            String sql = "SELECT c.crop_id, c.crop_name, c.quantity, c.price, u.username " +
                        "FROM crops c JOIN users u ON c.farmer_id = u.user_id " +
                        "WHERE c.quantity > 0";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            System.out.println("\nAvailable Crops: ");
            System.out.printf("%-5s %-15s %-15s %-10s %-10s%n", 
                "ID", "Crop Name", "Farmer", "Quantity", "Price/kg");
            
            boolean hasData = false;
            while (rs.next()) {
                hasData = true;
                System.out.printf("%-5d %-15s %-15s %-10.2f %-10.2f%n",
                    rs.getInt("crop_id"),
                    rs.getString("crop_name"),
                    rs.getString("username"),
                    rs.getDouble("quantity"),
                    rs.getDouble("price"));
            }
            
            if (!hasData) {
                System.out.println("No crops available!");
            }
            
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.out.println("Error fetching crops!");
            e.printStackTrace();
        }
    }
    
    // Buy crop
    public void buyCrop() {
        Connection localConn = null;
        try {
            viewAvailableCrops();
            System.out.print("\nEnter crop ID to buy: ");
            int cropId = scanner.nextInt();
            System.out.print("Enter quantity to buy (kg): ");
            double buyQuantity = scanner.nextDouble();
            scanner.nextLine();
            
            if (buyQuantity <= 0) {
                throw new InvalidQuantityException("Buy quantity must be greater than zero!");
            }
            
            // Start transaction
            localConn = conn;
            localConn.setAutoCommit(false);
            
            // Check available quantity
            String checkSql = "SELECT quantity, price FROM crops WHERE crop_id = ?";
            PreparedStatement checkStmt = localConn.prepareStatement(checkSql);
            checkStmt.setInt(1, cropId);
            ResultSet rs = checkStmt.executeQuery();
            
            if (rs.next()) {
                double availableQty = rs.getDouble("quantity");
                double price = rs.getDouble("price");
                
                if (buyQuantity > availableQty) {
                    throw new InvalidQuantityException("Not enough stock! Available: " + availableQty + " kg");
                }
                
                double totalPrice = buyQuantity * price;
                
                // Update crop quantity
                String updateSql = "UPDATE crops SET quantity = quantity - ? WHERE crop_id = ?";
                PreparedStatement updateStmt = localConn.prepareStatement(updateSql);
                updateStmt.setDouble(1, buyQuantity);
                updateStmt.setInt(2, cropId);
                updateStmt.executeUpdate();
                
                // Commit transaction
                localConn.commit();
                
                // Save purchase to file
                DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                String currentDate = dtf.format(LocalDateTime.now());
                
                // Get crop name for the file
                String getCropNameSql = "SELECT crop_name FROM crops WHERE crop_id = ?";
                PreparedStatement cropNameStmt = localConn.prepareStatement(getCropNameSql);
                cropNameStmt.setInt(1, cropId);
                ResultSet cropRs = cropNameStmt.executeQuery();
                String cropName = cropRs.next() ? cropRs.getString("crop_name") : "Unknown";
                cropRs.close();
                cropNameStmt.close();
                
                FileHandling.savePurchase(currentBuyer.getUserId(), currentBuyer.getUsername(), 
                                         cropId, cropName, buyQuantity, totalPrice, currentDate);
                
                System.out.println("\nPurchase Successful!");
                System.out.println("Quantity: " + buyQuantity + " kg");
                System.out.println("Total Price: Rs. " + totalPrice);
                System.out.println("Purchase Date: " + currentDate);
                
                updateStmt.close();
            } else {
                System.out.println("Crop not found!");
            }
            
            rs.close();
            checkStmt.close();
            localConn.setAutoCommit(true);
            
        } catch (InvalidQuantityException e) {
            System.out.println("Error: " + e.getMessage());
            try {
                if (localConn != null) localConn.rollback();
            } catch (SQLException se) {
                se.printStackTrace();
            }
        } catch (SQLException e) {
            System.out.println("Error during purchase!");
            e.printStackTrace();
            try {
                if (localConn != null) localConn.rollback();
            } catch (SQLException se) {
                se.printStackTrace();
            }
        } catch (Exception e) {
            System.out.println("Invalid input!");
            scanner.nextLine();
        } finally {
            try {
                if (localConn != null) localConn.setAutoCommit(true);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
    
    // View purchase history
    public void viewPurchaseHistory() {
        FileHandling.showPurchases(currentBuyer.getUserId());
    }
    
    // Buyer menu
    public void showMenu() {
        boolean running = true;
        while (running) {
            currentBuyer.displayMenu(); // polymorphism
            try {
                int choice = scanner.nextInt();
                scanner.nextLine();
                
                switch (choice) {
                    case 1:
                        viewAvailableCrops();
                        break;
                    case 2:
                        buyCrop();
                        break;
                    case 3:
                        viewPurchaseHistory();
                        break;
                    case 4:
                        currentBuyer.logout();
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