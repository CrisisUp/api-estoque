package dev.cristiano.estoque.exception;

public class SupplierNotFoundException extends RuntimeException {
    public SupplierNotFoundException() {
        super("Fornecedor não encontrado");
    }
}