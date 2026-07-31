package dev.cristiano.estoque.repository;

import dev.cristiano.estoque.domain.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.util.UUID;

public interface ProductRepository extends JpaRepository<Product, UUID> {

    Optional<Product> findBySku(String sku);
    boolean existsBySku(String sku);

    boolean existsByCategoryId(UUID categoryId);
    boolean existsBySupplierId(UUID supplierId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Product p WHERE p.id = :id")
    Optional<Product> findByIdWithPessimisticLock(UUID id);

    @EntityGraph(attributePaths = {"category", "supplier"})
    Page<Product> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"category", "supplier"})
    Optional<Product> findById(UUID id);
}