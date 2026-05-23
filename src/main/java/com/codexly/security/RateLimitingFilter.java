package com.codexly.security;

import com.codexly.common.dto.ResponseDto;
import com.codexly.common.util.JwtUtil;
import com.google.gson.Gson;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
@Order(1)
@RequiredArgsConstructor
public class RateLimitingFilter extends OncePerRequestFilter {

    private final ConcurrentHashMap<String, Bucket> loginBuckets = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Bucket> checkoutBuckets = new ConcurrentHashMap<>();
    private final JwtUtil jwtUtil;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return request.getServletPath().startsWith("/actuator");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String path = request.getServletPath();
        String method = request.getMethod();

        if ("POST".equalsIgnoreCase(method) && "/iam/sign-in".equals(path)) {
            String ip = resolveClientIp(request);
            Bucket bucket = loginBuckets.computeIfAbsent(ip, k -> buildLoginBucket());
            if (!bucket.tryConsume(1)) {
                log.warn("rate limit exceeded login ip={}", ip);
                rejectRequest(response, "Demasiados intentos de inicio de sesión. Intenta de nuevo en 5 minutos.");
                return;
            }
        }

        if ("POST".equalsIgnoreCase(method) && "/sales/checkout".equals(path)) {
            String userId = resolveUserId(request);
            if (userId != null) {
                Bucket bucket = checkoutBuckets.computeIfAbsent(userId, k -> buildCheckoutBucket());
                if (!bucket.tryConsume(1)) {
                    log.warn("rate limit exceeded checkout userId={}", userId);
                    rejectRequest(response, "Demasiadas solicitudes de checkout. Intenta de nuevo en un momento.");
                    return;
                }
            }
        }

        filterChain.doFilter(request, response);
    }

    private String resolveClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    private String resolveUserId(HttpServletRequest request) {
        String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) return null;
        try {
            return jwtUtil.getSubject(jwtUtil.getToken(authHeader)).toString();
        } catch (Exception e) {
            return null;
        }
    }

    private void rejectRequest(HttpServletResponse response, String message) throws IOException {
        ResponseDto<?> dto = ResponseDto.builder()
                .code(429)
                .message(message)
                .build();
        response.setStatus(429);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write(new Gson().toJson(dto));
    }

    private Bucket buildLoginBucket() {
        return Bucket.builder()
                .addLimit(Bandwidth.builder()
                        .capacity(10)
                        .refillIntervally(10, Duration.ofMinutes(5))
                        .build())
                .build();
    }

    private Bucket buildCheckoutBucket() {
        return Bucket.builder()
                .addLimit(Bandwidth.builder()
                        .capacity(5)
                        .refillIntervally(5, Duration.ofMinutes(1))
                        .build())
                .build();
    }
}
