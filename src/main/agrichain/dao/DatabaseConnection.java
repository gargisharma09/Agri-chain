package main.agrichain.dao;

import java.sql.*;
import java.io.File;

// Database connection class using Singleton pattern
public class DatabaseConnection {
    private static Connection connection = null;
    private static final String DB_URL = "jdbc:sqlite:Database/agro.db";

    
    // Private constructor to prevent instantiation
    private DatabaseConnection() {
    }
    
    // Get database connection
    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                // Create Database directory if it doesn't exist
                File dbDir = new File("Database");
                if (!dbDir.exists()) {
                    dbDir.mkdirs();
                    System.out.println("Database directory created!");
                }
                
                // Load SQLite JDBC driver
                Class.forName("org.sqlite.JDBC");
                connection = DriverManager.getConnection(DB_URL);
                System.out.println("Database connected successfully!");
                createTables(); // Create tables if not exist
            }
        } catch (ClassNotFoundException e) {
            System.out.println("SQLite JDBC driver not found!");
            e.printStackTrace();
        } catch (SQLException e) {
            System.out.println("Database connection error!");
            e.printStackTrace();
        }
        return connection;
    }
    
    // Create necessary tables
    private static void createTables() {
        try {
            Statement stmt = connection.createStatement();
            
            // Users table
            String userTable = "CREATE TABLE IF NOT EXISTS users (" +
                             "user_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                             "username TEXT UNIQUE NOT NULL," +
                             "password TEXT NOT NULL," +
                             "user_type TEXT NOT NULL," +
                             "extra_info TEXT)";
            stmt.execute(userTable);
            
            // Crops table
            String cropTable = "CREATE TABLE IF NOT EXISTS crops (" +
                             "crop_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                             "farmer_id INTEGER NOT NULL," +
                             "crop_name TEXT NOT NULL," +
                             "quantity REAL NOT NULL," +
                             "price REAL NOT NULL," +
                             "FOREIGN KEY(farmer_id) REFERENCES users(user_id))";
            stmt.execute(cropTable);
            
            stmt.close();
        } catch (SQLException e) {
            System.out.println("Error creating tables!");
            e.printStackTrace();
        }
    }
    
    // Close connection
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Database connection closed!");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}