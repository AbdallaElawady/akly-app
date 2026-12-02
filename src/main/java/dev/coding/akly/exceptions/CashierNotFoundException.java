package dev.coding.akly.exceptions;

public class CashierNotFoundException extends RuntimeException {

    public CashierNotFoundException(String message) {
        super(message);
    }
}
