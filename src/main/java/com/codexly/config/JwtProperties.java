package com.codexly.config;

import io.jsonwebtoken.security.Keys;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "codexly.authentication.jwt")
public class JwtProperties {

    private String internalSecret;
    private int internalExpiration;
    private String externalSecret;
    private int externalExpiration;
    private int externalRefreshExpiration;

    public SecretKey internalKey() {
        return Keys.hmacShaKeyFor(internalSecret.getBytes(StandardCharsets.UTF_8));
    }

    public SecretKey externalKey() {
        return Keys.hmacShaKeyFor(externalSecret.getBytes(StandardCharsets.UTF_8));
    }
}
