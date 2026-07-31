package dev.cristiano.estoque.repository;

import dev.cristiano.estoque.domain.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SupplierRepository extends JpaRepository<Supplier, UUID> {
    boolean existsByCnpj(String cnpj);
    Optional<Supplier> findByCnpj(String cnpj);
}