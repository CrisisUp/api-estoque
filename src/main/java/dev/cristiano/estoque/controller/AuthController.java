package dev.cristiano.estoque.controller;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import dev.cristiano.estoque.config.JpaUserDetailsService;
import dev.cristiano.estoque.domain.User;
import dev.cristiano.estoque.repository.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Auth")
public class AuthController {

    private final Algorithm algorithm;
    private final JpaUserDetailsService userDetailsService;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;

    @PostMapping("/login")
    @Operation(summary = "Autenticar e obter token JWT")
    public ResponseEntity<Map<String, String>> login(@Valid @RequestBody LoginRequest request) {
        var userDetails = userDetailsService.loadUserByUsername(request.username());

        if (!passwordEncoder.matches(request.password(), userDetails.getPassword())) {
            throw new BadCredentialsException("Senha inválida");
        }

        String role = userDetails.getAuthorities().stream()
                .findFirst()
                .map(a -> a.getAuthority().replace("ROLE_", ""))
                .orElse("VIEWER");

        String token = JWT.create()
                .withIssuer("api-estoque")
                .withSubject(request.username())
                .withClaim("role", role)
                .withIssuedAt(Instant.now())
                .withExpiresAt(Instant.now().plus(24, ChronoUnit.HOURS))
                .sign(algorithm);

        return ResponseEntity.ok(Map.of("token", token, "type", "Bearer"));
    }

    @PostMapping("/register")
    @Operation(summary = "Registrar novo usuário")
    public ResponseEntity<Map<String, String>> register(@Valid @RequestBody RegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            return ResponseEntity.status(409)
                    .body(Map.of("error", "Usuário já existe"));
        }

        User user = User.builder()
                .username(request.username())
                .password(passwordEncoder.encode(request.password()))
                .role(request.role() != null ? request.role() : "ADMIN")
                .enabled(true)
                .build();
        userRepository.save(user);

        return ResponseEntity.status(201)
                .body(Map.of("message", "Usuário cadastrado com sucesso"));
    }
}

record LoginRequest(@NotEmpty String username, @NotEmpty String password) {}

record RegisterRequest(
        @NotEmpty @Size(min = 3, max = 50) String username,
        @NotEmpty @Size(min = 4, max = 100) String password,
        String role) {}