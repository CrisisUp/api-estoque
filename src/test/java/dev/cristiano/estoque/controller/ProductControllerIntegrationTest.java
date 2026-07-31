package dev.cristiano.estoque.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.cristiano.estoque.controller.dto.ProductRequest;
import dev.cristiano.estoque.domain.Product;
import dev.cristiano.estoque.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProductControllerIntegrationTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProductRepository productRepository;

    @BeforeEach
    void setUp() {
        productRepository.deleteAll();
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void shouldCreateAndListProduct() throws Exception {
        ProductRequest request = new ProductRequest(
                "Teclado", "Desc", "SKU-001",
                BigDecimal.valueOf(199.90), 10, null, null);

        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Teclado"))
                .andExpect(jsonPath("$.sku").value("SKU-001"))
                .andExpect(jsonPath("$.price").value(199.90));

        assertThat(productRepository.count()).isEqualTo(1);

        mockMvc.perform(get("/products?page=0&size=10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.totalPages").value(1));
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void shouldRejectDuplicateSkuWith409() throws Exception {
        Product product = new Product();
        product.setName("Existente");
        product.setSku("SKU-DUP");
        product.setPrice(BigDecimal.TEN);
        product.setQuantity(5);
        productRepository.saveAndFlush(product);

        ProductRequest request = new ProductRequest(
                "Novo", "Desc", "SKU-DUP",
                BigDecimal.valueOf(10), 5, null, null);

        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").isNotEmpty());
    }

    @Test
    void shouldReturn404WhenProductNotFound() throws Exception {
        mockMvc.perform(get("/products/00000000-0000-0000-0000-000000000000"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void shouldDeleteProduct() throws Exception {
        Product product = new Product();
        product.setName("ParaDeletar");
        product.setSku("SKU-DEL");
        product.setPrice(BigDecimal.TEN);
        product.setQuantity(3);
        product = productRepository.saveAndFlush(product);

        mockMvc.perform(delete("/products/{id}", product.getId()))
                .andExpect(status().isNoContent());

        assertThat(productRepository.existsById(product.getId())).isFalse();
    }

    @Test
    void shouldForbidWriteWithoutAuth() throws Exception {
        ProductRequest request = new ProductRequest(
                "SemAuth", "Desc", "SKU-NO-AUTH",
                BigDecimal.valueOf(10), 5, null, null);

        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "viewer", roles = "VIEWER")
    void shouldForbidWriteForViewerRole() throws Exception {
        ProductRequest request = new ProductRequest(
                "Viewer", "Desc", "SKU-VIEWER",
                BigDecimal.valueOf(10), 5, null, null);

        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }
}
