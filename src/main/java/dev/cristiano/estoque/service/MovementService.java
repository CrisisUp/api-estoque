package dev.cristiano.estoque.service;

import dev.cristiano.estoque.controller.dto.MovementResponse;
import dev.cristiano.estoque.service.dto.MovementCommand;

import java.util.List;
import java.util.UUID;

public interface MovementService {
    MovementResponse create(MovementCommand command);
    List<MovementResponse> findByProductId(UUID productId);
    List<MovementResponse> findAll();
}