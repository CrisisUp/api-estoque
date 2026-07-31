package dev.cristiano.estoque.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import dev.cristiano.estoque.controller.dto.ProductResponse;
import dev.cristiano.estoque.domain.Category;
import dev.cristiano.estoque.domain.Movement;
import dev.cristiano.estoque.domain.MovementType;
import dev.cristiano.estoque.domain.Product;
import dev.cristiano.estoque.domain.Supplier;
import dev.cristiano.estoque.exception.CategoryNotFoundException;
import dev.cristiano.estoque.exception.InsufficientStockException;
import dev.cristiano.estoque.exception.ProductNotFoundException;
import dev.cristiano.estoque.exception.SkuAlreadyExistsException;
import dev.cristiano.estoque.exception.SupplierNotFoundException;
import dev.cristiano.estoque.repository.CategoryRepository;
import dev.cristiano.estoque.repository.MovementRepository;
import dev.cristiano.estoque.repository.ProductRepository;
import dev.cristiano.estoque.repository.SupplierRepository;
import dev.cristiano.estoque.service.dto.ProductCommand;
import dev.cristiano.estoque.service.impl.ProductServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    @Mock
    private ProductRepository productRepository;
    @Mock
    private CategoryRepository categoryRepository;
    @Mock
    private SupplierRepository supplierRepository;
    @Mock
    private MovementRepository movementRepository;

    @InjectMocks
    private ProductServiceImpl service;

    private final ProductCommand command = new ProductCommand("Teclado", "Desc", "SKU-001",
            BigDecimal.valueOf(150), 10, null, null);

    @Test
    void create_ShouldReturnProductResponse() {
        when(productRepository.existsBySku("SKU-001")).thenReturn(false);
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> {
            Product p = inv.getArgument(0);
            p.setId(UUID.randomUUID());
            return p;
        });

        var response = service.create(command);
        assertNotNull(response.id());
        assertEquals("Teclado", response.name());
        assertEquals("SKU-001", response.sku());
    }

    @Test
    void create_ShouldThrow_WhenSkuExists() {
        when(productRepository.existsBySku("SKU-001")).thenReturn(true);
        assertThrows(SkuAlreadyExistsException.class, () -> service.create(command));
        verify(productRepository, never()).save(any());
    }

    @Test
    void create_ShouldThrow_WhenCategoryNotFound() {
        when(productRepository.existsBySku("SKU-001")).thenReturn(false);
        when(categoryRepository.findById(any())).thenReturn(Optional.empty());

        var cmd = new ProductCommand("Teclado", "Desc", "SKU-001",
                BigDecimal.valueOf(150), 10, UUID.randomUUID(), null);
        assertThrows(CategoryNotFoundException.class, () -> service.create(cmd));
    }

    @Test
    void create_ShouldThrow_WhenSupplierNotFound() {
        when(productRepository.existsBySku("SKU-001")).thenReturn(false);
        when(supplierRepository.findById(any())).thenReturn(Optional.empty());

        var cmd = new ProductCommand("Teclado", "Desc", "SKU-001",
                BigDecimal.valueOf(150), 10, null, UUID.randomUUID());
        assertThrows(SupplierNotFoundException.class, () -> service.create(cmd));
    }

    @Test
    void create_WithCategoryAndSupplier_ShouldAssociate() {
        var catId = UUID.randomUUID();
        var supId = UUID.randomUUID();
        var category = new Category();
        category.setId(catId);
        category.setName("Periféricos");
        var supplier = new Supplier();
        supplier.setId(supId);
        supplier.setName("Tech Supply");
        supplier.setCnpj("11222333000181");

        when(productRepository.existsBySku("SKU-001")).thenReturn(false);
        when(categoryRepository.findById(catId)).thenReturn(Optional.of(category));
        when(supplierRepository.findById(supId)).thenReturn(Optional.of(supplier));
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> {
            Product p = inv.getArgument(0);
            p.setId(UUID.randomUUID());
            return p;
        });

        var cmd = new ProductCommand("Teclado", "Desc", "SKU-001",
                BigDecimal.valueOf(150), 10, catId, supId);
        var response = service.create(cmd);

        assertNotNull(response.category());
        assertEquals("Periféricos", response.category().name());
        assertNotNull(response.supplier());
        assertEquals("Tech Supply", response.supplier().name());
    }

    @Test
    void findById_ShouldReturnProduct() {
        var id = UUID.randomUUID();
        var product = new Product();
        product.setId(id);
        product.setName("Teclado");
        product.setSku("SKU-001");
        product.setPrice(BigDecimal.TEN);
        product.setQuantity(5);
        when(productRepository.findById(id)).thenReturn(Optional.of(product));

        var response = service.findById(id);
        assertEquals("Teclado", response.name());
        assertEquals("SKU-001", response.sku());
    }

    @Test
    void findById_ShouldThrow_WhenNotFound() {
        when(productRepository.findById(any())).thenReturn(Optional.empty());
        assertThrows(ProductNotFoundException.class, () -> service.findById(UUID.randomUUID()));
    }

    @Test
    void findAll_ShouldReturnPagedProducts() {
        var product = new Product();
        product.setId(UUID.randomUUID());
        product.setName("Teclado");
        product.setSku("SKU-001");
        product.setPrice(BigDecimal.TEN);
        product.setQuantity(5);
        Page<Product> page = new PageImpl<>(List.of(product));

        when(productRepository.findAll(any(PageRequest.class))).thenReturn(page);

        var result = service.findAll(0, 10, Sort.by("name"), null);
        assertEquals(1, result.getContent().size());
        assertEquals("Teclado", result.getContent().get(0).name());
    }

    @Test
    void update_ShouldReturnUpdatedProduct() {
        var id = UUID.randomUUID();
        var existing = new Product();
        existing.setId(id);
        existing.setName("Teclado");
        existing.setSku("SKU-001");

        when(productRepository.findById(id)).thenReturn(Optional.of(existing));
        when(productRepository.findBySku("SKU-002")).thenReturn(Optional.empty());
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));
        when(movementRepository.save(any(Movement.class))).thenAnswer(inv -> {
            Movement m = inv.getArgument(0);
            m.setId(UUID.randomUUID());
            return m;
        });

        var cmd = new ProductCommand("Teclado Mecânico", "Desc nova", "SKU-002",
                BigDecimal.valueOf(200), 15, null, null);
        var response = service.update(id, cmd);

        assertEquals("Teclado Mecânico", response.name());
        assertEquals("SKU-002", response.sku());
        // quantity 0 -> 15: registra ENTRY de ajuste
        verify(movementRepository).save(argThat(m ->
                m.getType() == MovementType.ENTRY && m.getQuantity() == 15));
    }

    @Test
    void update_ShouldThrow_WhenSkuAlreadyUsedByOtherProduct() {
        var id = UUID.randomUUID();
        var otherId = UUID.randomUUID();
        var existing = new Product();
        existing.setId(id);
        var otherProduct = new Product();
        otherProduct.setId(otherId);
        otherProduct.setSku("SKU-002");

        when(productRepository.findById(id)).thenReturn(Optional.of(existing));
        when(productRepository.findBySku("SKU-002")).thenReturn(Optional.of(otherProduct));

        var cmd = new ProductCommand("Teclado", "Desc", "SKU-002",
                BigDecimal.valueOf(200), 15, null, null);
        assertThrows(SkuAlreadyExistsException.class, () -> service.update(id, cmd));
    }

    @Test
    void deleteById_ShouldCallRepository() {
        var id = UUID.randomUUID();
        var product = new Product();
        product.setId(id);
        when(productRepository.findById(id)).thenReturn(Optional.of(product));

        service.deleteById(id);
        verify(productRepository).delete(product);
    }

    @Test
    void deleteById_ShouldThrow_WhenNotFound() {
        when(productRepository.findById(any())).thenReturn(Optional.empty());
        assertThrows(ProductNotFoundException.class, () -> service.deleteById(UUID.randomUUID()));
    }

    @Test
    void getStock_ShouldReturnStockResponse() {
        var id = UUID.randomUUID();
        var product = new Product();
        product.setId(id);
        product.setName("Teclado");
        product.setSku("SKU-001");
        product.setQuantity(10);
        when(productRepository.findById(id)).thenReturn(Optional.of(product));

        var stock = service.getStock(id);
        assertEquals(10, stock.quantity());
        assertEquals("SKU-001", stock.sku());
    }

    @Test
    void findAll_ShouldReturnTotalElements() {
        var product = new Product();
        product.setId(UUID.randomUUID());
        product.setName("Teclado");
        product.setSku("SKU-001");
        product.setPrice(BigDecimal.TEN);
        product.setQuantity(5);
        Page<Product> page = new PageImpl<>(List.of(product));

        when(productRepository.findAll(any(PageRequest.class))).thenReturn(page);

        var result = service.findAll(0, 10, Sort.by("name"), null);
        assertEquals(1, result.getTotalElements());
    }

    @Test
    void findAll_WithSearch_ShouldUseRepositorySearch() {
        var product = new Product();
        product.setId(UUID.randomUUID());
        product.setName("Teclado Mecânico");
        product.setSku("SKU-001");
        product.setPrice(BigDecimal.TEN);
        product.setQuantity(5);
        Page<Product> page = new PageImpl<>(List.of(product));

        when(productRepository.findByNameContainingIgnoreCaseOrSkuContainingIgnoreCase(
                eq("teclado"), eq("teclado"), any(PageRequest.class))).thenReturn(page);

        var result = service.findAll(0, 10, Sort.by("name"), "teclado");
        assertEquals(1, result.getContent().size());
        assertEquals("Teclado Mecânico", result.getContent().get(0).name());
        verify(productRepository, never()).findAll(any(PageRequest.class));
    }

    @Test
    void update_WithoutQuantityChange_ShouldNotCreateMovement() {
        var id = UUID.randomUUID();
        var existing = new Product();
        existing.setId(id);
        existing.setName("Teclado");
        existing.setSku("SKU-001");
        existing.setQuantity(10);

        when(productRepository.findById(id)).thenReturn(Optional.of(existing));
        when(productRepository.findBySku("SKU-001")).thenReturn(Optional.of(existing));
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        var cmd = new ProductCommand("Teclado", "Desc", "SKU-001",
                BigDecimal.valueOf(200), 10, null, null);
        service.update(id, cmd);

        verify(movementRepository, never()).save(any(Movement.class));
    }

    @Test
    void update_ShouldThrow_WhenQuantityBecomesNegative() {
        var id = UUID.randomUUID();
        var existing = new Product();
        existing.setId(id);
        existing.setName("Teclado");
        existing.setSku("SKU-001");
        existing.setQuantity(5);

        when(productRepository.findById(id)).thenReturn(Optional.of(existing));
        when(productRepository.findBySku("SKU-001")).thenReturn(Optional.of(existing));

        var cmd = new ProductCommand("Teclado", "Desc", "SKU-001",
                BigDecimal.valueOf(200), -1, null, null);
        assertThrows(InsufficientStockException.class, () -> service.update(id, cmd));

        // Não deve persistir nada nem criar movimentação
        verify(productRepository, never()).save(any(Product.class));
        verify(movementRepository, never()).save(any(Movement.class));
    }

    @Test
    void update_WithQuantityDecrease_ShouldCreateExitMovement() {
        var id = UUID.randomUUID();
        var existing = new Product();
        existing.setId(id);
        existing.setName("Teclado");
        existing.setSku("SKU-001");
        existing.setQuantity(10);

        when(productRepository.findById(id)).thenReturn(Optional.of(existing));
        when(productRepository.findBySku("SKU-001")).thenReturn(Optional.of(existing));
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));
        when(movementRepository.save(any(Movement.class))).thenAnswer(inv -> {
            Movement m = inv.getArgument(0);
            m.setId(UUID.randomUUID());
            return m;
        });

        var cmd = new ProductCommand("Teclado", "Desc", "SKU-001",
                BigDecimal.valueOf(200), 4, null, null);
        service.update(id, cmd);

        verify(movementRepository).save(argThat(m ->
                m.getType() == MovementType.EXIT && m.getQuantity() == 6));
    }
}