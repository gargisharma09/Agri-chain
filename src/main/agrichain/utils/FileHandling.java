package main.agrichain.utils;

import java.io.File;
import java.io.FileWriter;
import java.util.Scanner;

public class FileHandling {
    private static final String PURCHASE_FILE = "purchases.txt";
    
    // Create purchase file if it doesn't exist
    public static void createFile() {
        try {
            File file = new File(PURCHASE_FILE);
            if (!file.exists()) {
                file.createNewFile();
            }
        } catch (Exception e) {
            System.out.println("Error creating file!");
        }
    }
    
    // Save purchase to file
    public static void savePurchase(int buyerId, String buyerName, int cropId, 
                                   String cropName, double quantity, double totalPrice, String date) {
        try {
            FileWriter writer = new FileWriter(PURCHASE_FILE, true);
            writer.write(buyerId + "|" + buyerName + "|" + cropId + "|" + cropName + "|" + 
                        quantity + "|" + totalPrice + "|" + date + "\n");
            writer.close();
        } catch (Exception e) {
            System.out.println("Error saving purchase!");
        }
    }
    
    // Read and display purchases for a specific buyer
    public static void showPurchases(int buyerId) {
        try {
            File file = new File(PURCHASE_FILE);
            if (!file.exists()) {
                System.out.println("No purchases yet!");
                return;
            }
            
            Scanner scanner = new Scanner(file);
            System.out.println("\nYour Purchase History:");
            System.out.println("Crop Name\tQuantity\tTotal Price\tDate");
            System.out.println("-----------------------------------------------------------");
            
            boolean found = false;
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                String[] parts = line.split("\\|");
                
                int fileBuyerId = Integer.parseInt(parts[0]);
                if (fileBuyerId == buyerId) {
                    found = true;
                    String cropName = parts[3];
                    String quantity = parts[4];
                    String totalPrice = parts[5];
                    String date = parts[6];
                    
                    System.out.println(cropName + "\t\t" + quantity + "\t\t" + totalPrice + "\t\t" + date);
                }
            }
            scanner.close();
            
            if (!found) {
                System.out.println("No purchases yet!");
            }
        } catch (Exception e) {
            System.out.println("Error reading purchases!");
        }
    }
}
