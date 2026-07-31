package dev.cristiano.estoque.repository;

import dev.cristiano.estoque.domain.Movement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface MovementRepository extends JpaRepository<Movement, UUID> {

    /** Lista movimentações de um produto (mais recentes primeiro), com o produto carregado. */
    @EntityGraph(attributePaths = {"product"})
    Page<Movement> findByProductId(UUID productId, Pageable pageable);

    /** Lista movimentações (mais recentes primeiro), com o produto carregado. */
    @EntityGraph(attributePaths = {"product"})
    Page<Movement> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
