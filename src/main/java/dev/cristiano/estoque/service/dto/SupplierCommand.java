package dev.cristiano.estoque.service.dto;

public record SupplierCommand(String name, String cnpj, String contact, String email, String phone) {
}