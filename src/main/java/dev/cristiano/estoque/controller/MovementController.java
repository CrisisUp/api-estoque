package dev.cristiano.estoque.controller;

import dev.cristiano.estoque.controller.dto.MovementRequest;
import dev.cristiano.estoque.controller.dto.MovementResponse;
import dev.cristiano.estoque.controller.dto.PagedResponse;
import dev.cristiano.estoque.service.MovementService;
import dev.cristiano.estoque.service.dto.MovementCommand;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/movements")
@RequiredArgsConstructor
@Validated
@Tag(name = "Movement")
public class MovementController {

    private final MovementService service;

    @PostMapping
    public ResponseEntity<MovementResponse> create(@Valid @RequestBody MovementRequest request) {
        MovementCommand command = new MovementCommand(request.productId(), request.type(),
                request.quantity(), request.reason());
        MovementResponse response = service.create(command);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.id()).toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping
    public ResponseEntity<PagedResponse<MovementResponse>> findAll(
            @RequestParam(required = false) UUID productId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") @org.hibernate.validator.constraints.Range(min = 1, max = 100) int size) {
        Page<MovementResponse> result = productId != null
                ? service.findByProductId(productId, page, size)
                : service.findAll(page, size);
        var response = new PagedResponse<>(result.getContent(), page, size,
                result.getTotalElements(), result.getTotalPages());
        return ResponseEntity.ok(response);
    }
}
