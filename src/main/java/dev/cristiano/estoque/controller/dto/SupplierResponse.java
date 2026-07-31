package dev.cristiano.estoque.controller.dto;

import java.util.UUID;

public record SupplierResponse(UUID id, String name, String cnpj, String contact, String email, String phone) {
}