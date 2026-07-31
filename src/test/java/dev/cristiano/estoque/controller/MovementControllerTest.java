package dev.cristiano.estoque.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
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
        when(service.findAll(0, 20)).thenReturn(Page.empty());
        var resp = controller.findAll(null, 0, 20);
        assertEquals(200, resp.getStatusCode().value());
        assertEquals(0, resp.getBody().total());
    }

    @Test
    void findByProductId_ShouldReturn200() {
        var pid = UUID.randomUUID();
        when(service.findByProductId(pid, 0, 20)).thenReturn(Page.empty());
        var resp = controller.findAll(pid, 0, 20);
        assertEquals(200, resp.getStatusCode().value());
        assertEquals(0, resp.getBody().total());
    }
}
