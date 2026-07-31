package dev.cristiano.estoque.controller;

import dev.cristiano.estoque.controller.dto.PagedResponse;
import dev.cristiano.estoque.controller.dto.ProductRequest;
import dev.cristiano.estoque.controller.dto.ProductResponse;
import dev.cristiano.estoque.controller.dto.StockResponse;
import dev.cristiano.estoque.service.ProductService;
import dev.cristiano.estoque.service.dto.ProductCommand;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.UUID;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
@Validated
@Tag(name = "Product")
public class ProductController {

    private final ProductService service;

    @PostMapping
    public ResponseEntity<ProductResponse> create(@Valid @RequestBody ProductRequest request) {
        ProductCommand command = new ProductCommand(request.name(), request.description(), request.sku(),
                request.price(), request.quantity(), request.categoryId(), request.supplierId());
        ProductResponse response = service.create(command);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.id()).toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping
    public ResponseEntity<PagedResponse<ProductResponse>> findAll(
            @RequestParam(defaultValue = "0") @org.hibernate.validator.constraints.Range(min = 0) int page,
            @RequestParam(defaultValue = "10") @org.hibernate.validator.constraints.Range(min = 1, max = 100) int size,
            @RequestParam(defaultValue = "name") String sort,
            @RequestParam(defaultValue = "asc") String dir,
            @RequestParam(required = false) String search) {
        var direction = dir.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;
        Page<ProductResponse> productPage = service.findAll(page, size, Sort.by(direction, sort), search);
        var response = new PagedResponse<>(
                productPage.getContent(), page, size,
                productPage.getTotalElements(), productPage.getTotalPages());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> update(@PathVariable UUID id, @Valid @RequestBody ProductRequest request) {
        ProductCommand command = new ProductCommand(request.name(), request.description(), request.sku(),
                request.price(), request.quantity(), request.categoryId(), request.supplierId());
        return ResponseEntity.ok(service.update(id, command));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable UUID id) {
        service.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/stock")
    public ResponseEntity<StockResponse> getStock(@PathVariable UUID id) {
        return ResponseEntity.ok(service.getStock(id));
    }
}
