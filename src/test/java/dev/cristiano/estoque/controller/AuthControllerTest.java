package dev.cristiano.estoque.controller;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.*;

import com.auth0.jwt.algorithms.Algorithm;
import dev.cristiano.estoque.config.JpaUserDetailsService;
import dev.cristiano.estoque.controller.advice.GlobalExceptionHandler;
import dev.cristiano.estoque.domain.User;
import dev.cristiano.estoque.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private JpaUserDetailsService userDetailsService;
    @Mock
    private UserRepository userRepository;

    private MockMvc mockMvc;
    private final Algorithm algorithm = Algorithm.HMAC256("test-secret");
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @BeforeEach
    void setup() {
        var controller = new AuthController(algorithm, userDetailsService, encoder, userRepository);
        mockMvc = standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void login_ShouldReturn200_WhenCredentialsValid() throws Exception {
        var hashedPassword = encoder.encode("admin123");
        UserDetails userDetails = new org.springframework.security.core.userdetails.User(
                "admin", hashedPassword, true, true, true, true, List.of());
        when(userDetailsService.loadUserByUsername("admin")).thenReturn(userDetails);

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"admin123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.type").value("Bearer"));
    }

    @Test
    void login_ShouldReturn401_WhenPasswordInvalid() throws Exception {
        var hashedPassword = encoder.encode("admin123");
        UserDetails userDetails = new org.springframework.security.core.userdetails.User(
                "admin", hashedPassword, true, true, true, true, List.of());
        when(userDetailsService.loadUserByUsername("admin")).thenReturn(userDetails);

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"senha-errada\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void login_ShouldReturn401_WhenUserNotFound() throws Exception {
        when(userDetailsService.loadUserByUsername("unknown"))
                .thenThrow(new org.springframework.security.core.userdetails.UsernameNotFoundException("not found"));

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"unknown\",\"password\":\"123\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void register_ShouldReturn201() throws Exception {
        when(userRepository.existsByUsername("novouser")).thenReturn(false);

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"novouser\",\"password\":\"senha123\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Usuário cadastrado com sucesso"));

        verify(userRepository).save(any(User.class));
    }

    @Test
    void register_ShouldReturn409_WhenUsernameExists() throws Exception {
        when(userRepository.existsByUsername("admin")).thenReturn(true);

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"senha123\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("Usuário já existe"));

        verify(userRepository, never()).save(any());
    }
}