package com.codexly.security;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@Setter
@Getter
@ConfigurationProperties(prefix = "codexly.security")
public class SecurityProperties {
    private List<PublicPath> publicPaths;

    @Setter
    @Getter
    public static class PublicPath {
        private String path;
        private String method;
    }
}
