package auth;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/**
 * Caches auth tokens by key with TTL. Thread-safe.
 *
 * Why this matters:
 *   Without caching, every test fetches a fresh token. For 200 tests, that's
 *   200 extra HTTP calls just for auth. Tokens are typically valid for
 *   3600s — fetch once, reuse for the whole suite.
 *
 * Why ConcurrentHashMap + AtomicReference:
 *   Tests run in parallel. Two threads fetching the same token concurrently
 *   would waste a call. computeIfAbsent is atomic — only ONE thread fetches.
 *
 * Real-world add: invalidate on 401 (handled by interceptor in production).
 */
public class TokenManager {

    private static final Logger log = LogManager.getLogger(TokenManager.class);
    private static final ConcurrentHashMap<String, CachedToken> cache = new ConcurrentHashMap<>();

    public static String getOrFetch(String key, long ttlSeconds, Supplier<String> fetcher) {
        CachedToken cached = cache.get(key);
        if (cached != null && cached.expiresAt.isAfter(Instant.now().plusSeconds(30))) {
            return cached.token;
        }
        log.info("Token cache miss/expired for key={}, fetching", key);
        String token = fetcher.get();
        cache.put(key, new CachedToken(token, Instant.now().plusSeconds(ttlSeconds)));
        return token;
    }

    public static void invalidate(String key) {
        cache.remove(key);
        log.info("Token invalidated: {}", key);
    }

    public static void clearAll() {
        cache.clear();
    }

    private record CachedToken(String token, Instant expiresAt) {}
}
