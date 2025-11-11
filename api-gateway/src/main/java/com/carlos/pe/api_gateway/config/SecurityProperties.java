package com.carlos.pe.api_gateway.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
@ConfigurationProperties(prefix = "security")
@Data
public class SecurityProperties {

    private List<String> publicPaths;
    private List<RoleRule> roleRules;

    @Data
    public static class RoleRule {
        private String path;
        private List<String> roles;
        private List<String> methods;
    }
}