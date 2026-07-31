package dev.cristiano.estoque.controller;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.*;

import java.util.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.*;
import dev.cristiano.estoque.controller.advice.GlobalExceptionHandler;
import dev.cristiano.estoque.controller.dto.*;
import dev.cristiano.estoque.service.SupplierService;
import dev.cristiano.estoque.exception.SupplierNotFoundException;

@ExtendWith(MockitoExtension.class)
class SupplierControllerTest {

    @Mock
    private SupplierService service;

    @InjectMocks
    private SupplierController controller;

    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        mockMvc = standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void create_ShouldReturn201() throws Exception {
        when(service.create(any())).thenReturn(new SupplierResponse(UUID.randomUUID(), "Tech Supply", "12345678000199", "João", "joao@tech.com", "11999999999"));
        mockMvc.perform(post("/suppliers")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Tech Supply\",\"cnpj\":\"11222333000181\",\"contact\":\"João\",\"email\":\"joao@tech.com\",\"phone\":\"11999999999\"}"))
                .andExpect(status().isCreated());
    }

    @Test
    void findAll_ShouldReturn200() throws Exception {
        when(service.findAll()).thenReturn(List.of());
        mockMvc.perform(get("/suppliers"))
                .andExpect(status().isOk());
    }

    @Test
    void findById_ShouldReturn404() throws Exception {
        when(service.findById(any())).thenThrow(new SupplierNotFoundException());
        mockMvc.perform(get("/suppliers/{id}", UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }

    @Test
    void delete_ShouldReturn204() throws Exception {
        var id = UUID.randomUUID();
        doNothing().when(service).deleteById(id);
        mockMvc.perform(delete("/suppliers/{id}", id))
                .andExpect(status().isNoContent());
    }
}
