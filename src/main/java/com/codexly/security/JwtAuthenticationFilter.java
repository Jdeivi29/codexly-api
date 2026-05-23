package com.codexly.security;

import com.codexly.common.dto.ResponseDto;
import com.codexly.common.exception.BaseCoreException;
import com.codexly.common.exception.ForbiddenException;
import com.codexly.common.exception.UnauthorizedException;
import com.codexly.common.util.JwtUtil;
import com.codexly.module.iam.dto.PermissionDto;
import com.google.gson.Gson;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final SecurityProperties securityProperties;
    private final JwtUtil jwtUtil;

    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    public JwtAuthenticationFilter(
            SecurityProperties securityProperties,
            JwtUtil jwtUtil
    ) {
        this.securityProperties = securityProperties;
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws IOException, ServletException {

        if (isPublic(request)) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
            if (jwtUtil.isMissingToken(authHeader)) {
                throw new UnauthorizedException(
                        getClass().getSimpleName(),
                        "doFilterInternal",
                        "No autorizado."
                );
            }

            String token = jwtUtil.getToken(authHeader);
            jwtUtil.validateToken(token, "EXTERNAL");

            String status = jwtUtil.getStatus(token);
            if (!isChangePasswordRequest(request)) {
                validateUserStatus(status);
            }

            var roles = jwtUtil.getRoles(token);

            List<GrantedAuthority> authorities = new ArrayList<>();
            roles.forEach(r -> authorities.add(new SimpleGrantedAuthority("ROLE_" + r.getName())));

            List<PermissionDto> permissions = roles.stream()
                    .flatMap(r -> r.getPermissions().stream())
                    .toList();

            if (!isChangePasswordRequest(request)) {
                boolean hasAccess = permissions.stream().anyMatch(p ->
                        pathMatcher.match(p.getPath(), request.getServletPath()) &&
                                p.getMethod().equalsIgnoreCase(request.getMethod())
                );

                if (!hasAccess) {
                    throw new ForbiddenException(
                            getClass().getSimpleName(),
                            "doFilterInternal",
                            "Permiso denegado."
                    );
                }
            }

            UUID subject = jwtUtil.getSubject(token);

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(subject, null, authorities);

            SecurityContextHolder.getContext().setAuthentication(authentication);
            filterChain.doFilter(request, response);

        } catch (Exception e) {
            SecurityContextHolder.clearContext();
            handleException(e, response);
        }
    }

    private boolean isChangePasswordRequest(HttpServletRequest request) {
        return pathMatcher.match("/iam/change-password", request.getServletPath())
                && "PATCH".equalsIgnoreCase(request.getMethod());
    }

    private void validateUserStatus(String status) {
        if ("INACTIVE".equals(status)) {
            throw new UnauthorizedException(getClass().getSimpleName(), "validateUserStatus",
                    "La cuenta requiere activación. Revisa tu correo electrónico.");
        }
        if ("BLOCKED".equals(status)) {
            throw new UnauthorizedException(getClass().getSimpleName(), "validateUserStatus",
                    "La cuenta está bloqueada. Contacta soporte.");
        }
        if ("PASSWORD_RECOVERY".equals(status)) {
            throw new UnauthorizedException(getClass().getSimpleName(), "validateUserStatus",
                    "Debes cambiar tu contraseña antes de continuar.");
        }
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();
        return path.startsWith("/actuator")
                || path.startsWith("/swagger-ui")
                || path.startsWith("/v3/api-docs")
                || path.equals("/swagger-ui.html");
    }

    private boolean isPublic(HttpServletRequest request) {
        if (securityProperties.getPublicPaths() == null) {
            return false;
        }

        return securityProperties.getPublicPaths().stream().anyMatch(p ->
                pathMatcher.match(p.getPath(), request.getServletPath()) &&
                        (p.getMethod() == null ||
                                p.getMethod().isBlank() ||
                                p.getMethod().equalsIgnoreCase(request.getMethod()))
        );
    }

    private void handleException(Exception e, HttpServletResponse response) throws IOException {
        ResponseDto<?> dto;

        if (e instanceof BaseCoreException base) {
            dto = base.getResponseDto();
        } else {
            dto = ResponseDto.builder()
                    .code(500)
                    .message("Internal server error")
                    .build();
        }

        response.setStatus(dto.getCode());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write(new Gson().toJson(dto));
    }
}
