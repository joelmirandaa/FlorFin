package br.com.florfin.user;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

/** Bloqueia por 15 minutos um e-mail que errou a senha 5 vezes seguidas. Em memória: uma instância só. */
@Component
public class LoginAttemptLimiter {

    private static final int MAX_FAILURES = 5;
    private static final Duration LOCK = Duration.ofMinutes(15);

    private record Attempts(int failures, Instant lastFailure) {
    }

    private final Map<String, Attempts> attempts = new ConcurrentHashMap<>();

    public boolean isBlocked(String email) {
        Attempts current = attempts.get(key(email));
        if (current == null || current.failures() < MAX_FAILURES) {
            return false;
        }
        if (Instant.now().isAfter(current.lastFailure().plus(LOCK))) {
            attempts.remove(key(email));
            return false;
        }
        return true;
    }

    public void failed(String email) {
        attempts.merge(key(email), new Attempts(1, Instant.now()),
                (old, ignored) -> new Attempts(old.failures() + 1, Instant.now()));
    }

    public void succeeded(String email) {
        attempts.remove(key(email));
    }

    private static String key(String email) {
        return email.trim().toLowerCase();
    }
}
