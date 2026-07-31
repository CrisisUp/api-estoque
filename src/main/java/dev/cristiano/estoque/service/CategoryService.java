package dev.cristiano.estoque.service;

import dev.cristiano.estoque.controller.dto.CategoryResponse;
import dev.cristiano.estoque.service.dto.CategoryCommand;

import java.util.List;
import java.util.UUID;

public interface CategoryService {
    CategoryResponse create(CategoryCommand command);
    List<CategoryResponse> findAll();
    CategoryResponse findById(UUID id);
    CategoryResponse update(UUID id, CategoryCommand command);
    void deleteById(UUID id);
}