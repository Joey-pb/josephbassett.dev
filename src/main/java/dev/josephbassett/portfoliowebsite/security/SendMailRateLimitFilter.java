package dev.josephbassett.portfoliowebsite.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Clock;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class SendMailRateLimitFilter extends OncePerRequestFilter {

    private final Clock clock = Clock.systemUTC();
    private final Map<String, TokenBucket> buckets = new ConcurrentHashMap<>();

    private final int capacity;
    private final int refillPerMinute;

    public SendMailRateLimitFilter(
            @Value("${rate.limit.sendmail.capacity:5}") int capacity,
            @Value("${rate.limit.sendmail.refill-per-minute:3}") int refillPerMinute
    ) {
        if (capacity <= 0) throw new IllegalArgumentException("rate.limit.sendmail.capacity must be > 0");
        if (refillPerMinute <= 0) throw new IllegalArgumentException("rate.limit.sendmail.refill-per-minute must be > 0");
        this.capacity = capacity;
        this.refillPerMinute = refillPerMinute;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !("POST".equalsIgnoreCase(request.getMethod()) && "/sendMail".equals(request.getRequestURI()));
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        String key = clientIp(request);

        TokenBucket bucket = buckets.computeIfAbsent(key, k -> new TokenBucket(capacity, refillPerMinute));
        boolean allowed = bucket.tryConsume(clock.millis());

        if (!allowed) {
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setContentType("text/plain; charset=UTF-8");
            // Optional: hint for well-behaved clients
            response.setHeader("Retry-After", "60");
            response.getWriter().write("Too many requests. Please try again later.");
            return;
        }

        filterChain.doFilter(request, response);
    }

    private String clientIp(HttpServletRequest request) {
        // If you later put this behind a reverse proxy, configure it to set X-Forwarded-For.
        String xff = request.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isBlank()) {
            // First IP in the list is the original client
            int comma = xff.indexOf(',');
            return (comma >= 0 ? xff.substring(0, comma) : xff).trim();
        }
        return request.getRemoteAddr();
    }

    private static final class TokenBucket {
        private final int capacity;
        private final double refillTokensPerMillis;

        private double tokens;
        private long lastRefillAtMillis;

        private TokenBucket(int capacity, int refillPerMinute) {
            this.capacity = capacity;
            this.refillTokensPerMillis = refillPerMinute / 60_000.0;
            this.tokens = capacity;
            this.lastRefillAtMillis = 0L;
        }

        private synchronized boolean tryConsume(long nowMillis) {
            if (lastRefillAtMillis == 0L) {
                lastRefillAtMillis = nowMillis;
            }
            refill(nowMillis);

            if (tokens >= 1.0) {
                tokens -= 1.0;
                return true;
            }
            return false;
        }

        private void refill(long nowMillis) {
            long elapsed = Math.max(0L, nowMillis - lastRefillAtMillis);
            if (elapsed == 0L) return;

            double add = elapsed * refillTokensPerMillis;
            if (add > 0) {
                tokens = Math.min(capacity, tokens + add);
                lastRefillAtMillis = nowMillis;
            }
        }
    }
}