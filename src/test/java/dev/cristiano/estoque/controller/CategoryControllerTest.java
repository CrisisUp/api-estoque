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
import dev.cristiano.estoque.service.CategoryService;
import dev.cristiano.estoque.exception.CategoryNotFoundException;

@ExtendWith(MockitoExtension.class)
class CategoryControllerTest {

    @Mock
    private CategoryService service;

    @InjectMocks
    private CategoryController controller;

    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        mockMvc = standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void create_ShouldReturn201() throws Exception {
        when(service.create(any())).thenReturn(new CategoryResponse(UUID.randomUUID(), "Tech", "Desc"));
        mockMvc.perform(post("/categories")
                .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Tech\",\"description\":\"Desc\"}"))
                .andExpect(status().isCreated());
    }

    @Test
    void findAll_ShouldReturn200() throws Exception {
        when(service.findAll()).thenReturn(List.of());
        mockMvc.perform(get("/categories"))
                .andExpect(status().isOk());
    }

    @Test
    void findById_ShouldReturn404() throws Exception {
        when(service.findById(any())).thenThrow(new CategoryNotFoundException());
        mockMvc.perform(get("/categories/{id}", UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }

    @Test
    void delete_ShouldReturn204() throws Exception {
        var id = UUID.randomUUID();
        doNothing().when(service).deleteById(id);
        mockMvc.perform(delete("/categories/{id}", id))
                .andExpect(status().isNoContent());
    }
}