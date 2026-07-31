package dev.cristiano.estoque.controller.dto;

import dev.cristiano.estoque.domain.MovementType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.UUID;

public record MovementRequest(
        @NotNull UUID productId,
        @NotNull MovementType type,
        @Positive int quantity,
        String reason) {
}
