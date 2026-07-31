package dev.cristiano.estoque.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import dev.cristiano.estoque.controller.dto.*;
import dev.cristiano.estoque.service.MovementService;
import dev.cristiano.estoque.domain.MovementType;

@ExtendWith(MockitoExtension.class)
class MovementControllerTest {

    @Mock
    private MovementService service;

    @InjectMocks
    private MovementController controller;

    @Test
    void findAll_ShouldReturn200() {
        when(service.findAll()).thenReturn(List.of());
        var resp = controller.findAll(null);
        assertEquals(200, resp.getStatusCode().value());
    }

    @Test
    void findByProductId_ShouldReturn200() {
        var pid = UUID.randomUUID();
        when(service.findByProductId(pid)).thenReturn(List.of());
        var resp = controller.findAll(pid);
        assertEquals(200, resp.getStatusCode().value());
    }
}
