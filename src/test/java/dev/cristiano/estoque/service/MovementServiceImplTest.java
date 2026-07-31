package dev.cristiano.estoque.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import dev.cristiano.estoque.domain.Movement;
import dev.cristiano.estoque.domain.MovementType;
import dev.cristiano.estoque.domain.Product;
import dev.cristiano.estoque.exception.InsufficientStockException;
import dev.cristiano.estoque.exception.ProductNotFoundException;
import dev.cristiano.estoque.repository.MovementRepository;
import dev.cristiano.estoque.repository.ProductRepository;
import dev.cristiano.estoque.service.dto.MovementCommand;
import dev.cristiano.estoque.service.impl.MovementServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ExtendWith(MockitoExtension.class)
class MovementServiceImplTest {

    @Mock
    private MovementRepository movementRepository;
    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private MovementServiceImpl service;

    @Test
    void createEntry_ShouldIncreaseQuantity() {
        var productId = UUID.randomUUID();
        var product = new Product();
        product.setId(productId);
        product.setQuantity(10);

        when(productRepository.findByIdWithPessimisticLock(productId)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));
        when(movementRepository.save(any(Movement.class))).thenAnswer(inv -> {
            Movement m = inv.getArgument(0);
            m.setId(UUID.randomUUID());
            return m;
        });

        var cmd = new MovementCommand(productId, MovementType.ENTRY, 5, "Compra");
        var response = service.create(cmd);

        assertEquals(15, product.getQuantity());
        assertNotNull(response.id());
        assertEquals(MovementType.ENTRY, response.type());
    }

    @Test
    void createExit_ShouldDecreaseQuantity() {
        var productId = UUID.randomUUID();
        var product = new Product();
        product.setId(productId);
        product.setQuantity(10);

        when(productRepository.findByIdWithPessimisticLock(productId)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));
        when(movementRepository.save(any(Movement.class))).thenAnswer(inv -> {
            Movement m = inv.getArgument(0);
            m.setId(UUID.randomUUID());
            return m;
        });

        var cmd = new MovementCommand(productId, MovementType.EXIT, 3, "Venda");
        var response = service.create(cmd);

        assertEquals(7, product.getQuantity());
        assertEquals(MovementType.EXIT, response.type());
    }

    @Test
    void createExit_ShouldThrow_WhenInsufficientStock() {
        var productId = UUID.randomUUID();
        var product = new Product();
        product.setId(productId);
        product.setQuantity(2);

        when(productRepository.findByIdWithPessimisticLock(productId)).thenReturn(Optional.of(product));

        var cmd = new MovementCommand(productId, MovementType.EXIT, 5, "Venda");
        assertThrows(InsufficientStockException.class, () -> service.create(cmd));
    }

    @Test
    void create_ShouldThrow_WhenProductNotFound() {
        when(productRepository.findByIdWithPessimisticLock(any())).thenReturn(Optional.empty());

        var cmd = new MovementCommand(UUID.randomUUID(), MovementType.ENTRY, 5, "Teste");
        assertThrows(ProductNotFoundException.class, () -> service.create(cmd));
    }

    @Test
    void findByProductId_ShouldReturnMovements() {
        var productId = UUID.randomUUID();
        var product = new Product();
        product.setId(productId);

        var movement = new Movement();
        movement.setId(UUID.randomUUID());
        movement.setProduct(product);
        movement.setType(MovementType.ENTRY);
        movement.setQuantity(10);

        when(movementRepository.findByProductId(eq(productId), any(PageRequest.class)))
                .thenReturn(new PageImpl<>(List.of(movement)));

        var result = service.findByProductId(productId, 0, 20);
        assertEquals(1, result.getContent().size());
        assertEquals(10, result.getContent().get(0).quantity());
    }

    @Test
    void findAll_ShouldReturnAllMovements() {
        var product = new Product();
        product.setId(UUID.randomUUID());

        var movement = new Movement();
        movement.setId(UUID.randomUUID());
        movement.setProduct(product);
        movement.setType(MovementType.EXIT);
        movement.setQuantity(3);

        when(movementRepository.findAllByOrderByCreatedAtDesc(any(PageRequest.class)))
                .thenReturn(new PageImpl<>(List.of(movement)));

        var result = service.findAll(0, 20);
        assertEquals(1, result.getContent().size());
        assertEquals(3, result.getContent().get(0).quantity());
    }
}