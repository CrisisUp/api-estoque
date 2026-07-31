package dev.cristiano.estoque.controller.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

public record CategoryRequest(
        @NotEmpty @Size(max = 100) String name,
        @Size(max = 500) String description) {
}