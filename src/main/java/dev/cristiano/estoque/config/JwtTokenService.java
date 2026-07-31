package dev.cristiano.estoque.config;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

/**
 * Geração e validação de tokens JWT.
 * <p>
 * Único ponto de emissão/verificação — o {@code issuer} sempre vem das
 * propriedades, garantindo que o token emitido no login seja aceito pelo filtro.
 */
@Component
public class JwtTokenService {

    private static final long EXPIRATION_HOURS = 24;

    private final Algorithm algorithm;
    private final JwtProperties properties;

    public JwtTokenService(Algorithm algorithm, JwtProperties properties) {
        this.algorithm = algorithm;
        this.properties = properties;
    }

    public String generateToken(String username, String role) {
        return JWT.create()
                .withIssuer(properties.issuer())
                .withSubject(username)
                .withClaim("role", role)
                .withIssuedAt(Instant.now())
                .withExpiresAt(Instant.now().plus(EXPIRATION_HOURS, ChronoUnit.HOURS))
                .sign(algorithm);
    }

    public DecodedJWT decodeToken(String token) {
        try {
            var verifier = JWT.require(algorithm)
                    .withIssuer(properties.issuer())
                    .build();
            return verifier.verify(token);
        } catch (JWTVerificationException e) {
            return null;
        }
    }
}
