package dev.cristiano.estoque.controller;

import dev.cristiano.estoque.controller.dto.SupplierRequest;
import dev.cristiano.estoque.controller.dto.SupplierResponse;
import dev.cristiano.estoque.service.SupplierService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/suppliers")
@RequiredArgsConstructor
@Tag(name = "Supplier")
public class SupplierController {

    private final SupplierService service;

    @PostMapping
    public ResponseEntity<SupplierResponse> create(@Valid @RequestBody SupplierRequest request) {
        dev.cristiano.estoque.service.dto.SupplierCommand command = new dev.cristiano.estoque.service.dto.SupplierCommand(
                request.name(), request.cnpj(), request.contact(), request.email(), request.phone());
        SupplierResponse response = service.create(command);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.id()).toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping
    public ResponseEntity<List<SupplierResponse>> findAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<SupplierResponse> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SupplierResponse> update(@PathVariable UUID id, @Valid @RequestBody SupplierRequest request) {
        dev.cristiano.estoque.service.dto.SupplierCommand command = new dev.cristiano.estoque.service.dto.SupplierCommand(
                request.name(), request.cnpj(), request.contact(), request.email(), request.phone());
        return ResponseEntity.ok(service.update(id, command));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable UUID id) {
        service.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}