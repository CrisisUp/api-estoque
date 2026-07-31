package dev.cristiano.estoque.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.cristiano.estoque.domain.User;
import dev.cristiano.estoque.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthIntegrationTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void shouldRegisterAndLogin() throws Exception {
        // Register (ADMIN autenticado)
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "username", "novo",
                                "password", "senha123"
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Usuário cadastrado com sucesso"));

        // Persisted with hashed password
        User saved = userRepository.findByUsername("novo").orElseThrow();
        assertThat(saved.getPassword()).isNotEqualTo("senha123");
        assertThat(passwordEncoder.matches("senha123", saved.getPassword())).isTrue();

        // Login
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "username", "novo",
                                "password", "senha123"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.type").value("Bearer"));
    }

    @Test
    void shouldForbidRegisterWithoutAdmin() throws Exception {
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "username", "novo",
                                "password", "senha123"
                        ))))
                .andExpect(status().isForbidden());

        assertThat(userRepository.count()).isZero();
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void shouldIgnoreClientRoleOnRegister() throws Exception {
        // Registro cria VIEWER mesmo quando o cliente envia role ADMIN
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "username", "admin",
                                "password", "senha123",
                                "role", "ADMIN"
                        ))))
                .andExpect(status().isCreated());

        User saved = userRepository.findByUsername("admin").orElseThrow();
        assertThat(saved.getRole()).isEqualTo("VIEWER");
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void shouldRejectRegisterWithDuplicateUsername() throws Exception {
        // First register
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "username", "duplicado",
                                "password", "senha123"
                        ))))
                .andExpect(status().isCreated());

        // Duplicate register -> 409
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "username", "duplicado",
                                "password", "outra123"
                        ))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("Usuário já existe"));

        assertThat(userRepository.count()).isEqualTo(1);
    }

    @Test
    void shouldRejectLoginWithWrongPassword() throws Exception {
        User user = User.builder()
                .username("admin")
                .password(passwordEncoder.encode("correta"))
                .role("ADMIN")
                .enabled(true)
                .build();
        userRepository.save(user);

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "username", "admin",
                                "password", "errada"
                        ))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Credenciais inválidas"));
    }
}
