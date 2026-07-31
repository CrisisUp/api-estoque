package dev.cristiano.estoque.controller;

import dev.cristiano.estoque.config.JpaUserDetailsService;
import dev.cristiano.estoque.config.JwtTokenService;
import dev.cristiano.estoque.config.LoginRateLimiter;
import dev.cristiano.estoque.domain.User;
import dev.cristiano.estoque.repository.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Auth")
public class AuthController {

    private final JwtTokenService jwtTokenService;
    private final JpaUserDetailsService userDetailsService;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final LoginRateLimiter loginRateLimiter;

    @PostMapping("/login")
    @Operation(summary = "Autenticar e obter token JWT")
    public ResponseEntity<Map<String, String>> login(@Valid @RequestBody LoginRequest request,
                                                     HttpServletRequest httpRequest) {
        String rateLimitKey = httpRequest.getRemoteAddr() + ":" + request.username();
        if (!loginRateLimiter.tryAcquire(rateLimitKey)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body(Map.of("error", "Muitas tentativas de login. Aguarde alguns minutos e tente novamente."));
        }

        var userDetails = userDetailsService.loadUserByUsername(request.username());

        if (!passwordEncoder.matches(request.password(), userDetails.getPassword())) {
            throw new BadCredentialsException("Senha inválida");
        }

        // Login com sucesso zera o contador de tentativas para a chave
        loginRateLimiter.reset(rateLimitKey);

        String role = userDetails.getAuthorities().stream()
                .findFirst()
                .map(a -> a.getAuthority().replace("ROLE_", ""))
                .orElse("VIEWER");

        String token = jwtTokenService.generateToken(request.username(), role);

        return ResponseEntity.ok(Map.of("token", token, "type", "Bearer"));
    }

    @PostMapping("/register")
    @Operation(summary = "Registrar novo usuário (acesso ADMIN; o novo usuário nasce como VIEWER)")
    public ResponseEntity<Map<String, String>> register(@Valid @RequestBody RegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            return ResponseEntity.status(409)
                    .body(Map.of("error", "Usuário já existe"));
        }

        // O papel é sempre VIEWER: sem escalonamento de privilégio via registro
        User user = User.builder()
                .username(request.username())
                .password(passwordEncoder.encode(request.password()))
                .role("VIEWER")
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
