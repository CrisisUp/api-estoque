package dev.cristiano.estoque.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Propriedades de configuração do JWT.
 * <p>
 * Valida que {@code JWT_SECRET} exista e tenha pelo menos 32 caracteres — segredos
 * curtos tornam o HMAC-SHA256 trivial de forçar.
 */
@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {

    private static final int MIN_SECRET_LENGTH = 32;

    private String secret;
    private String issuer = "api-estoque";

    public void setSecret(String secret) {
        if (secret == null || secret.isBlank()) {
            throw new IllegalArgumentException(
                    "JWT_SECRET não configurada. Defina a variável de ambiente JWT_SECRET com uma chave de no mínimo 32 caracteres.");
        }
        if (secret.length() < MIN_SECRET_LENGTH) {
            throw new IllegalArgumentException(
                    "JWT_SECRET muito curta. Use uma chave de no mínimo " + MIN_SECRET_LENGTH + " caracteres.");
        }
        this.secret = secret;
    }

    public void setIssuer(String issuer) {
        if (issuer != null && !issuer.isBlank()) {
            this.issuer = issuer;
        }
    }

    public String secret() {
        return secret;
    }

    public String issuer() {
        return issuer;
    }
}
