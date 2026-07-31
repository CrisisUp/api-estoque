package dev.cristiano.estoque.exception;

public class SupplierNotFoundException extends RuntimeException {
    public SupplierNotFoundException() {
        super("Supplier not found");
    }
}