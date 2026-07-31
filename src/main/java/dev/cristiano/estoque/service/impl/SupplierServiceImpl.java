package dev.cristiano.estoque.service.impl;

import dev.cristiano.estoque.controller.dto.SupplierResponse;
import dev.cristiano.estoque.domain.Supplier;
import dev.cristiano.estoque.exception.SupplierNotFoundException;
import dev.cristiano.estoque.repository.SupplierRepository;
import dev.cristiano.estoque.service.SupplierService;
import dev.cristiano.estoque.service.dto.SupplierCommand;
import dev.cristiano.estoque.exception.CnpjAlreadyExistsException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SupplierServiceImpl implements SupplierService {

    private final SupplierRepository supplierRepository;

    @Override
    @Transactional
    public SupplierResponse create(SupplierCommand command) {
        if (supplierRepository.existsByCnpj(command.cnpj())) {
            throw new CnpjAlreadyExistsException();
        }

        Supplier supplier = new Supplier();
        supplier.setName(command.name());
        supplier.setCnpj(command.cnpj());
        supplier.setContact(command.contact());
        supplier.setEmail(command.email());
        supplier.setPhone(command.phone());
        supplier = supplierRepository.save(supplier);
        return toResponse(supplier);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SupplierResponse> findAll() {
        return supplierRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public SupplierResponse findById(UUID id) {
        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(SupplierNotFoundException::new);
        return toResponse(supplier);
    }

    @Override
    @Transactional
    public SupplierResponse update(UUID id, SupplierCommand command) {
        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(SupplierNotFoundException::new);

        Optional<Supplier> existingCnpj = supplierRepository.findByCnpj(command.cnpj());
        if (existingCnpj.isPresent() && !existingCnpj.get().getId().equals(id)) {
            throw new CnpjAlreadyExistsException();
        }

        supplier.setName(command.name());
        supplier.setCnpj(command.cnpj());
        supplier.setContact(command.contact());
        supplier.setEmail(command.email());
        supplier.setPhone(command.phone());
        supplier = supplierRepository.save(supplier);
        return toResponse(supplier);
    }

    @Override
    @Transactional
    public void deleteById(UUID id) {
        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(SupplierNotFoundException::new);
        supplierRepository.delete(supplier);
    }

    private SupplierResponse toResponse(Supplier supplier) {
        return new SupplierResponse(supplier.getId(), supplier.getName(), supplier.getCnpj(),
                supplier.getContact(), supplier.getEmail(), supplier.getPhone());
    }
}