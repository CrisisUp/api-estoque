package dev.cristiano.estoque.service.impl;

import dev.cristiano.estoque.controller.dto.CategoryResponse;
import dev.cristiano.estoque.controller.dto.ProductResponse;
import dev.cristiano.estoque.controller.dto.StockResponse;
import dev.cristiano.estoque.controller.dto.SupplierResponse;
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
import dev.cristiano.estoque.service.ProductService;
import dev.cristiano.estoque.service.dto.ProductCommand;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private static final String ADJUSTMENT_REASON = "Ajuste via edição";

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final SupplierRepository supplierRepository;
    private final MovementRepository movementRepository;

    @Override
    @Transactional
    public ProductResponse create(ProductCommand command) {
        if (productRepository.existsBySku(command.sku())) {
            throw new SkuAlreadyExistsException();
        }

        Category category = null;
        if (command.categoryId() != null) {
            category = categoryRepository.findById(command.categoryId())
                    .orElseThrow(CategoryNotFoundException::new);
        }

        Supplier supplier = null;
        if (command.supplierId() != null) {
            supplier = supplierRepository.findById(command.supplierId())
                    .orElseThrow(SupplierNotFoundException::new);
        }

        Product product = new Product();
        product.setName(command.name());
        product.setDescription(command.description());
        product.setSku(command.sku());
        product.setPrice(command.price());
        product.setQuantity(command.quantity());
        product.setCategory(category);
        product.setSupplier(supplier);

        product = productRepository.save(product);
        return toResponse(product);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse findById(UUID id) {
        Product product = productRepository.findById(id)
                .orElseThrow(ProductNotFoundException::new);
        return toResponse(product);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> findAll(int page, int size, Sort sort, String search) {
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Product> products;
        if (StringUtils.hasText(search)) {
            products = productRepository.findByNameContainingIgnoreCaseOrSkuContainingIgnoreCase(search, search, pageable);
        } else {
            products = productRepository.findAll(pageable);
        }
        return products.map(this::toResponse);
    }

    @Override
    @Transactional
    public ProductResponse update(UUID id, ProductCommand command) {
        Product product = productRepository.findById(id)
                .orElseThrow(ProductNotFoundException::new);

        Optional<Product> existingSku = productRepository.findBySku(command.sku());
        if (existingSku.isPresent() && !existingSku.get().getId().equals(id)) {
            throw new SkuAlreadyExistsException();
        }

        Category category = null;
        if (command.categoryId() != null) {
            category = categoryRepository.findById(command.categoryId())
                    .orElseThrow(CategoryNotFoundException::new);
        }

        Supplier supplier = null;
        if (command.supplierId() != null) {
            supplier = supplierRepository.findById(command.supplierId())
                    .orElseThrow(SupplierNotFoundException::new);
        }

        int oldQuantity = product.getQuantity();
        int delta = command.quantity() - oldQuantity;

        // Defesa em profundidade: nunca permitir saldo negativo na redução
        // (espelha a regra de negócio do MovementServiceImpl.create)
        if (delta < 0 && command.quantity() < 0) {
            throw new InsufficientStockException();
        }

        product.setName(command.name());
        product.setDescription(command.description());
        product.setSku(command.sku());
        product.setPrice(command.price());
        product.setQuantity(command.quantity());
        product.setCategory(category);
        product.setSupplier(supplier);

        product = productRepository.save(product);

        // Auditoria: se a quantidade mudou, registra a movimentação correspondente
        if (delta != 0) {
            Movement movement = new Movement();
            movement.setProduct(product);
            movement.setType(delta > 0 ? MovementType.ENTRY : MovementType.EXIT);
            movement.setQuantity(Math.abs(delta));
            movement.setReason(ADJUSTMENT_REASON);
            movementRepository.save(movement);
        }

        return toResponse(product);
    }

    @Override
    @Transactional
    public void deleteById(UUID id) {
        Product product = productRepository.findById(id)
                .orElseThrow(ProductNotFoundException::new);
        productRepository.delete(product);
    }

    @Override
    @Transactional(readOnly = true)
    public StockResponse getStock(UUID id) {
        Product product = productRepository.findById(id)
                .orElseThrow(ProductNotFoundException::new);
        return new StockResponse(product.getId(), product.getName(), product.getSku(), product.getQuantity());
    }

    private ProductResponse toResponse(Product product) {
        CategoryResponse categoryResponse = null;
        if (product.getCategory() != null) {
            categoryResponse = new CategoryResponse(product.getCategory().getId(), product.getCategory().getName(), product.getCategory().getDescription());
        }

        SupplierResponse supplierResponse = null;
        if (product.getSupplier() != null) {
            supplierResponse = new SupplierResponse(product.getSupplier().getId(), product.getSupplier().getName(), product.getSupplier().getCnpj(), product.getSupplier().getContact(), product.getSupplier().getEmail(), product.getSupplier().getPhone());
        }

        return new ProductResponse(product.getId(), product.getName(), product.getDescription(), product.getSku(), product.getPrice(), product.getQuantity(), categoryResponse, supplierResponse, product.getCreatedAt(), product.getUpdatedAt());
    }
}
