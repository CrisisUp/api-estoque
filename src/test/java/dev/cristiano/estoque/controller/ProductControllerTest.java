package dev.cristiano.estoque.controller;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.*;

import java.math.BigDecimal;
import java.util.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.*;
import dev.cristiano.estoque.controller.advice.GlobalExceptionHandler;
import dev.cristiano.estoque.controller.dto.*;
import dev.cristiano.estoque.service.ProductService;
import dev.cristiano.estoque.exception.ProductNotFoundException;

@ExtendWith(MockitoExtension.class)
class ProductControllerTest {

    @Mock
    private ProductService service;

    @InjectMocks
    private ProductController controller;

    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        mockMvc = standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void create_ShouldReturn201() throws Exception {
        when(service.create(any())).thenReturn(new ProductResponse(UUID.randomUUID(), "Teclado", "", "SKU1", BigDecimal.TEN, 10, null, null, null, null));
        mockMvc.perform(post("/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Teclado\",\"description\":\"\",\"sku\":\"SKU1\",\"price\":10,\"quantity\":10}"))
                .andExpect(status().isCreated());
    }

    @Test
    void findById_ShouldReturn404() throws Exception {
        when(service.findById(any())).thenThrow(new ProductNotFoundException());
        mockMvc.perform(get("/products/{id}", UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }

    @Test
    void getStock_ShouldReturn200() throws Exception {
        var id = UUID.randomUUID();
        when(service.getStock(id)).thenReturn(new StockResponse(id, "Teclado", "SKU1", 10));
        mockMvc.perform(get("/products/{id}/stock", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantity").value(10));
    }
}
