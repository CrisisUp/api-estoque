package dev.cristiano.estoque.service.impl;

import dev.cristiano.estoque.controller.dto.CategoryResponse;
import dev.cristiano.estoque.controller.dto.ProductResponse;
import dev.cristiano.estoque.controller.dto.StockResponse;
import dev.cristiano.estoque.controller.dto.SupplierResponse;
import dev.cristiano.estoque.domain.Category;
import dev.cristiano.estoque.domain.Product;
import dev.cristiano.estoque.domain.Supplier;
import dev.cristiano.estoque.repository.CategoryRepository;
import dev.cristiano.estoque.repository.ProductRepository;
import dev.cristiano.estoque.repository.SupplierRepository;
import dev.cristiano.estoque.service.ProductService;
import dev.cristiano.estoque.service.dto.ProductCommand;
import dev.cristiano.estoque.exception.CategoryNotFoundException;
import dev.cristiano.estoque.exception.ProductNotFoundException;
import dev.cristiano.estoque.exception.SkuAlreadyExistsException;
import dev.cristiano.estoque.exception.SupplierNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final SupplierRepository supplierRepository;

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
    public Page<ProductResponse> findAll(int page, int size, Sort sort) {
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Product> products = productRepository.findAll(pageable);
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
