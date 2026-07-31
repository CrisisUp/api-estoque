package dev.cristiano.estoque.service.impl;

import dev.cristiano.estoque.controller.dto.CategoryResponse;
import dev.cristiano.estoque.domain.Category;
import dev.cristiano.estoque.exception.CategoryNotFoundException;
import dev.cristiano.estoque.repository.CategoryRepository;
import dev.cristiano.estoque.service.CategoryService;
import dev.cristiano.estoque.service.dto.CategoryCommand;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository repository;

    @Override
    @Transactional
    public CategoryResponse create(CategoryCommand command) {
        Category category = new Category();
        category.setName(command.name());
        category.setDescription(command.description());
        category = repository.save(category);
        return toResponse(category);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponse> findAll() {
        return repository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CategoryResponse findById(UUID id) {
        Category category = repository.findById(id)
                .orElseThrow(CategoryNotFoundException::new);
        return toResponse(category);
    }

    @Override
    @Transactional
    public CategoryResponse update(UUID id, CategoryCommand command) {
        Category category = repository.findById(id)
                .orElseThrow(CategoryNotFoundException::new);
        category.setName(command.name());
        category.setDescription(command.description());
        category = repository.save(category);
        return toResponse(category);
    }

    @Override
    @Transactional
    public void deleteById(UUID id) {
        Category category = repository.findById(id)
                .orElseThrow(CategoryNotFoundException::new);
        repository.delete(category);
    }

    private CategoryResponse toResponse(Category category) {
        return new CategoryResponse(category.getId(), category.getName(), category.getDescription());
    }
}