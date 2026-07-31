package dev.cristiano.estoque.controller.dto;

import dev.cristiano.estoque.validation.CNPJ;
import jakarta.validation.constraints.NotEmpty;

public record SupplierRequest(
        @NotEmpty String name,
        @NotEmpty @CNPJ String cnpj,
        String contact,
        String email,
        String phone) {
}