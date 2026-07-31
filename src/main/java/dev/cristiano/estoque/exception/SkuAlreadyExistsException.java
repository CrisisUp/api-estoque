package dev.cristiano.estoque.exception;

public class SkuAlreadyExistsException extends RuntimeException {
    public SkuAlreadyExistsException() {
        super("SKU already exists");
    }
}