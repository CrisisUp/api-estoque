package dev.cristiano.estoque.service;

import dev.cristiano.estoque.controller.dto.SupplierResponse;
import dev.cristiano.estoque.service.dto.SupplierCommand;

import java.util.List;
import java.util.UUID;

public interface SupplierService {
    SupplierResponse create(SupplierCommand command);
    List<SupplierResponse> findAll();
    SupplierResponse findById(UUID id);
    SupplierResponse update(UUID id, SupplierCommand command);
    void deleteById(UUID id);
}