package dev.cristiano.estoque.controller.dto;

import dev.cristiano.estoque.domain.MovementType;
import java.time.LocalDateTime;
import java.util.UUID;

public record MovementResponse(UUID id, UUID productId, MovementType type, int quantity, String reason,
                               LocalDateTime createdAt) {
}
