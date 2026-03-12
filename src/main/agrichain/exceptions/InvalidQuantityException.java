package main.agrichain.exceptions;


// Custom exception class for invalid quantity
public class InvalidQuantityException extends Exception {
    
    // Constructor with message
    public InvalidQuantityException(String message) {
        super(message);
    }
    
    // Constructor without message
    public InvalidQuantityException() {
        super("Invalid quantity provided!");
    }
}
