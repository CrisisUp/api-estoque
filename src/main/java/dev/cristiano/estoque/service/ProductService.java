package dev.cristiano.estoque.service;

import dev.cristiano.estoque.controller.dto.ProductResponse;
import dev.cristiano.estoque.controller.dto.StockResponse;
import dev.cristiano.estoque.service.dto.ProductCommand;

import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;

public interface ProductService {
    ProductResponse create(ProductCommand command);
    ProductResponse findById(UUID id);
    Page<ProductResponse> findAll(int page, int size, Sort sort, String search);
    ProductResponse update(UUID id, ProductCommand command);
    void deleteById(UUID id);
    StockResponse getStock(UUID id);
}
