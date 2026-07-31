package dev.cristiano.estoque.exception;

public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException() {
        super("Estoque insuficiente para a saída solicitada");
    }
}