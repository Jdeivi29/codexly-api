package com.codexly.common.util;

import com.codexly.config.JwtProperties;
import com.codexly.module.iam.dto.JwtDto;
import com.codexly.module.iam.dto.RoleDto;
import com.google.gson.reflect.TypeToken;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class JwtUtil {

    private static final String CLAIM_ROLES  = "roles";
    private static final String CLAIM_STATUS = "status";
    private static final String TYPE_INTERNAL = "INTERNAL";

    private final JwtProperties   jwtProperties;
    private final DeserializeUtil deserializeUtil;

    public JwtDto generateExternalToken(UUID userId, List<RoleDto> roles, String status) {
        String token = Jwts.builder()
                .setSubject(userId.toString())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + (long) jwtProperties.getExternalExpiration() * 1000))
                .addClaims(Map.of(CLAIM_ROLES, roles, CLAIM_STATUS, status))
                .signWith(jwtProperties.externalKey(), SignatureAlgorithm.HS512)
                .compact();

        String refreshToken = Jwts.builder()
                .setSubject(userId.toString())
                .setId(UUID.randomUUID().toString())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + (long) jwtProperties.getExternalRefreshExpiration() * 1000))
                .signWith(jwtProperties.externalKey(), SignatureAlgorithm.HS512)
                .compact();

        return JwtDto.builder()
                .token(token)
                .refreshToken(refreshToken)
                .build();
    }

    public String generateInternalToken(UUID userId) {
        return Jwts.builder()
                .setSubject(userId.toString())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + (long) jwtProperties.getInternalExpiration() * 1000))
                .signWith(jwtProperties.internalKey(), SignatureAlgorithm.HS512)
                .compact();
    }

    public void validateToken(String token, String type) {
        try {
            SecretKey key = TYPE_INTERNAL.equals(type) ? jwtProperties.internalKey() : jwtProperties.externalKey();
            Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token);
        } catch (ExpiredJwtException e) {
            throw new com.codexly.common.exception.JwtExpiredException("Token expired");
        } catch (JwtException | IllegalArgumentException e) {
            throw new com.codexly.common.exception.JwtMalformedException("Invalid token");
        }
    }

    public boolean isMissingToken(String header) {
        return header == null || !header.startsWith("Bearer ");
    }

    public String getToken(String header) {
        if (isMissingToken(header)) throw new com.codexly.common.exception.JwtMalformedException("Missing token");
        return header.substring(7);
    }

    public UUID getSubject(String token) {
        try {
            String subject = Jwts.parserBuilder()
                    .setSigningKey(jwtProperties.externalKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody()
                    .getSubject();
            return UUID.fromString(subject);
        } catch (ExpiredJwtException e) {
            throw new com.codexly.common.exception.JwtExpiredException("Token expired");
        } catch (JwtException | IllegalArgumentException e) {
            throw new com.codexly.common.exception.JwtMalformedException("Invalid token");
        }
    }

    public String getStatus(String token) {
        try {
            return (String) Jwts.parserBuilder()
                    .setSigningKey(jwtProperties.externalKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody()
                    .get(CLAIM_STATUS);
        } catch (ExpiredJwtException e) {
            throw new com.codexly.common.exception.JwtExpiredException("Token expired");
        } catch (JwtException | IllegalArgumentException e) {
            throw new com.codexly.common.exception.JwtMalformedException("Invalid token");
        }
    }

    public List<RoleDto> getRoles(String token) {
        Object rawRoles;
        try {
            rawRoles = Jwts.parserBuilder()
                    .setSigningKey(jwtProperties.externalKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody()
                    .get(CLAIM_ROLES);
        } catch (ExpiredJwtException e) {
            throw new com.codexly.common.exception.JwtExpiredException("Token expired");
        } catch (JwtException | IllegalArgumentException e) {
            throw new com.codexly.common.exception.JwtMalformedException("Invalid token");
        }
        return deserializeUtil.deserializeList(rawRoles, new TypeToken<>() {});
    }
}
