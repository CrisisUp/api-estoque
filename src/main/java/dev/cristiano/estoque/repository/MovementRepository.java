package dev.cristiano.estoque.repository;

import dev.cristiano.estoque.domain.Movement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface MovementRepository extends JpaRepository<Movement, UUID> {

    List<Movement> findByProductIdOrderByCreatedAtDesc(UUID productId);
}