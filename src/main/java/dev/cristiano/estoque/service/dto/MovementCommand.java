package dev.cristiano.estoque.service.dto;

import dev.cristiano.estoque.domain.MovementType;
import java.util.UUID;

public record MovementCommand(UUID productId, MovementType type, int quantity, String reason) {
}