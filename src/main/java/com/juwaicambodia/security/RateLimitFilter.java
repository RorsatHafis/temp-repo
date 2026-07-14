package com.juwaicambodia.security;

import java.io.IOException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.http.HttpStatus;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class RateLimitFilter extends OncePerRequestFilter {

    private final Map<String, Bucket> ipBuckets = new ConcurrentHashMap<>();

    @Override
    protected void doFilterInternal (
        @NonNull HttpServletRequest request,
        @NonNull HttpServletResponse response,
        @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        if (!request.getRequestURI().startsWith("/api/v1/auth")) {

            filterChain.doFilter(request, response);
            return;

        }

        String clientIp = extractClientIp(request);
        Bucket bucket = ipBuckets.computeIfAbsent(clientIp, ip -> createBucket());

        if (bucket.tryConsume(1)) {

            filterChain.doFilter(request, response);

        } else {

            log.warn("Rate limit exceeded for IP: {} on endpoint: {}",
                clientIp, request.getRequestURI()
            );

            sendRateLimitResponse(response);

        }

    }

    private Bucket createBucket () {

        return Bucket.builder()
                .addLimit(Bandwidth.builder()
                    .capacity(10)
                    .refillGreedy(10, Duration.ofMinutes(1))
                    .build())
                .build();

    }

    private String extractClientIp (HttpServletRequest request) {

        String xForwardedFor = request.getHeader("X-Forwarded-For");

        if (xForwardedFor != null && !xForwardedFor.isBlank()) {

            return xForwardedFor.split(",")[0].trim();

        }

        return request.getRemoteAddr();

    }

    private void sendRateLimitResponse (HttpServletResponse response) throws IOException{

        response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String body = String.format("{\"success\":false,\"status\":429," +
                "\"message\":\"Too many requests. Please wait 1 minute before trying again.\"," +
                "\"timestamp\":\"%s\"}", 
                LocalDateTime.now()
        );

        response.getWriter().write(body);
        response.getWriter().flush();

    }
    
}
