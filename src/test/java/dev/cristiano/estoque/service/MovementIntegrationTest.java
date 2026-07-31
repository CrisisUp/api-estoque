package dev.cristiano.estoque.service;

import dev.cristiano.estoque.domain.Movement;
import dev.cristiano.estoque.domain.MovementType;
import dev.cristiano.estoque.domain.Product;
import dev.cristiano.estoque.repository.MovementRepository;
import dev.cristiano.estoque.repository.ProductRepository;
import dev.cristiano.estoque.service.dto.MovementCommand;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import dev.cristiano.estoque.exception.InsufficientStockException;

@SpringBootTest
@ActiveProfiles("test")
class MovementIntegrationTest {

    @Autowired
    private MovementService movementService;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private MovementRepository movementRepository;

    private Product product;

    @BeforeEach
    void setUp() {
        movementRepository.deleteAll();
        productRepository.deleteAll();

        product = new Product();
        product.setName("Mouse");
        product.setSku("SKU-MOUSE");
        product.setPrice(BigDecimal.valueOf(49.90));
        product.setQuantity(10);
        product = productRepository.saveAndFlush(product);
    }

    @Test
    void entryShouldIncreaseStockAndCreateMovement() {
        var response = movementService.create(
                new MovementCommand(product.getId(), MovementType.ENTRY, 5, "Compra"));

        assertThat(response.type()).isEqualTo(MovementType.ENTRY);
        assertThat(response.quantity()).isEqualTo(5);

        // Stock increased
        Product updated = productRepository.findById(product.getId()).orElseThrow();
        assertThat(updated.getQuantity()).isEqualTo(15);

        // Movement persisted
        assertThat(movementRepository.count()).isEqualTo(1);
    }

    @Test
    void exitShouldDecreaseStockAndCreateMovement() {
        var response = movementService.create(
                new MovementCommand(product.getId(), MovementType.EXIT, 3, "Venda"));

        assertThat(response.type()).isEqualTo(MovementType.EXIT);

        Product updated = productRepository.findById(product.getId()).orElseThrow();
        assertThat(updated.getQuantity()).isEqualTo(7);

        assertThat(movementRepository.count()).isEqualTo(1);
    }

    @Test
    void exitShouldThrowWhenInsufficientStock() {
        assertThatThrownBy(() -> movementService.create(
                new MovementCommand(product.getId(), MovementType.EXIT, 999, "Venda")))
                .isInstanceOf(InsufficientStockException.class);

        // No movement created, stock unchanged
        assertThat(movementRepository.count()).isZero();
        Product updated = productRepository.findById(product.getId()).orElseThrow();
        assertThat(updated.getQuantity()).isEqualTo(10);
    }

    @Test
    void multipleMovementsShouldAccumulate() {
        movementService.create(new MovementCommand(product.getId(), MovementType.ENTRY, 10, "Compra 1"));
        movementService.create(new MovementCommand(product.getId(), MovementType.EXIT, 4, "Venda 1"));
        movementService.create(new MovementCommand(product.getId(), MovementType.ENTRY, 2, "Compra 2"));

        Product updated = productRepository.findById(product.getId()).orElseThrow();
        assertThat(updated.getQuantity()).isEqualTo(10 + 10 - 4 + 2);

        assertThat(movementRepository.count()).isEqualTo(3);
    }
}
