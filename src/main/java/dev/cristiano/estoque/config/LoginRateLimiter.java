package dev.cristiano.estoque.config;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Limita tentativas de login por chave (IP + usuário) usando um bucket
 * de tokens em memória. Após N falhas, novas tentativas são recusadas
 * até que a janela expire ou o login tenha sucesso.
 * <p>
 * Buckets inativos são removidos periodicamente para evitar acúmulo de
 * memória em ataques distribuídos/robôs.
 */
@Slf4j
@Component
public class LoginRateLimiter {

    private static final int MAX_ATTEMPTS = 5;
    private static final Duration WINDOW = Duration.ofMinutes(15);
    private static final long CLEANUP_INTERVAL_MINUTES = 30;

    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();
    private ScheduledExecutorService cleanupScheduler;

    @PostConstruct
    void startCleanup() {
        cleanupScheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "login-rate-limiter-cleanup");
            t.setDaemon(true);
            return t;
        });
        cleanupScheduler.scheduleAtFixedRate(this::removeExpiredBuckets,
                CLEANUP_INTERVAL_MINUTES, CLEANUP_INTERVAL_MINUTES, TimeUnit.MINUTES);
    }

    @PreDestroy
    void stopCleanup() {
        if (cleanupScheduler != null) {
            cleanupScheduler.shutdownNow();
        }
    }

    public boolean tryAcquire(String key) {
        Bucket bucket = buckets.computeIfAbsent(key, k -> Bucket.builder()
                .addLimit(Bandwidth.classic(MAX_ATTEMPTS, Refill.greedy(MAX_ATTEMPTS, WINDOW)))
                .build());
        return bucket.tryConsume(1);
    }

    public void reset(String key) {
        buckets.remove(key);
    }

    /** Remove buckets que já retornaram ao estado cheio (sem tentativas pendentes). */
    void removeExpiredBuckets() {
        buckets.entrySet().removeIf(entry -> {
            try {
                // Capacidade total == disponível significa janela totalmente regenerada
                return entry.getValue().getAvailableTokens() >= MAX_ATTEMPTS;
            } catch (Exception e) {
                log.debug("Erro ao avaliar bucket de rate limit: {}", e.getMessage());
                return false;
            }
        });
    }
}
