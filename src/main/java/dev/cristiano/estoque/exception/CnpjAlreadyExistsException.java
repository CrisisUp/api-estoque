package dev.cristiano.estoque.exception;

public class CnpjAlreadyExistsException extends RuntimeException {
    public CnpjAlreadyExistsException() {
        super("CNPJ already exists");
    }
}