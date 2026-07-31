package dev.cristiano.estoque.service.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductCommand(String name, String description, String sku, BigDecimal price, int quantity,
                             UUID categoryId, UUID supplierId) {
}