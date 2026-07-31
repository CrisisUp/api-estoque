package dev.cristiano.estoque.service.impl;

import dev.cristiano.estoque.controller.dto.MovementResponse;
import dev.cristiano.estoque.domain.Movement;
import dev.cristiano.estoque.domain.MovementType;
import dev.cristiano.estoque.domain.Product;
import dev.cristiano.estoque.exception.InsufficientStockException;
import dev.cristiano.estoque.exception.ProductNotFoundException;
import dev.cristiano.estoque.repository.MovementRepository;
import dev.cristiano.estoque.repository.ProductRepository;
import dev.cristiano.estoque.service.MovementService;
import dev.cristiano.estoque.service.dto.MovementCommand;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MovementServiceImpl implements MovementService {

    private final MovementRepository movementRepository;
    private final ProductRepository productRepository;

    @Override
    @Transactional
    public MovementResponse create(MovementCommand command) {
        Product product = productRepository.findByIdWithPessimisticLock(command.productId())
                .orElseThrow(ProductNotFoundException::new);

        if (command.type() == MovementType.EXIT) {
            if (product.getQuantity() < command.quantity()) {
                throw new InsufficientStockException();
            }
            product.setQuantity(product.getQuantity() - command.quantity());
        } else {
            product.setQuantity(product.getQuantity() + command.quantity());
        }
        productRepository.save(product);

        Movement movement = new Movement();
        movement.setProduct(product);
        movement.setType(command.type());
        movement.setQuantity(command.quantity());
        movement.setReason(command.reason());
        movement = movementRepository.save(movement);

        return toResponse(movement);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MovementResponse> findByProductId(UUID productId, int page, int size) {
        return movementRepository.findByProductId(productId, PageRequest.of(page, size))
                .map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MovementResponse> findAll(int page, int size) {
        return movementRepository.findAllByOrderByCreatedAtDesc(PageRequest.of(page, size))
                .map(this::toResponse);
    }

    private MovementResponse toResponse(Movement movement) {
        return new MovementResponse(movement.getId(), movement.getProduct().getId(), movement.getType(),
                movement.getQuantity(), movement.getReason(), movement.getCreatedAt());
    }
}
