package com.csilvasoftware.apivalidator.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Validated
@ConfigurationProperties(prefix = "external-apis")
public record ExternalApisProperties(
        @Valid List<ExternalApiConfig> configs
) {
    public record ExternalApiConfig(
            Boolean enabled,
            @NotBlank String name,
            @NotBlank String method,
            @NotBlank String url,
            @NotNull Integer expectedStatus,
            Long timeoutMs,
            @Valid AuthConfig auth
    ) {
        public boolean isEnabled() {
            return enabled == null || enabled;
        }
    }

    public record AuthConfig(
            @NotNull AuthType type,
            String tokenUrl,
            Integer expectedStatus,
            String clientId,
            String clientSecret,
            String grantType,
            String scope,
            String staticToken,
            String username,
            String password
    ) {
    }

    public enum AuthType {
        NONE,
        BASIC,
        STATIC_BEARER,
        OAUTH2_CLIENT_CREDENTIALS
    }
}
