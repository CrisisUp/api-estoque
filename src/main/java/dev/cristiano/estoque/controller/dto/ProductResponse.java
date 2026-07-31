package dev.cristiano.estoque.controller.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record ProductResponse(UUID id, String name, String description, String sku, BigDecimal price, int quantity,
                              CategoryResponse category, SupplierResponse supplier,
                              LocalDateTime createdAt, LocalDateTime updatedAt) {
}