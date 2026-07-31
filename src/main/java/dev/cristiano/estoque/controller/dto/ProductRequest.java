package dev.cristiano.estoque.controller.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.UUID;

public record ProductRequest(
        @NotEmpty @Size(max = 100) String name,
        @Size(max = 500) String description,
        @NotEmpty @Size(max = 50) String sku,
        @NotNull @Positive BigDecimal price,
        @PositiveOrZero int quantity,
        UUID categoryId,
        UUID supplierId) {
}