package dev.cristiano.estoque.service;

import dev.cristiano.estoque.controller.dto.MovementResponse;
import dev.cristiano.estoque.service.dto.MovementCommand;
import org.springframework.data.domain.Page;

import java.util.UUID;

public interface MovementService {
    MovementResponse create(MovementCommand command);

    /** Movimentações de um produto, paginadas (mais recentes primeiro). */
    Page<MovementResponse> findByProductId(UUID productId, int page, int size);

    /** Todas as movimentações, paginadas (mais recentes primeiro). */
    Page<MovementResponse> findAll(int page, int size);
}
