package dev.cristiano.estoque.controller.dto;

import java.util.UUID;

public record StockResponse(UUID productId, String productName, String sku, int quantity) {
}