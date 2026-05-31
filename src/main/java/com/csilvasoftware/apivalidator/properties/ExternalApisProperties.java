package com.csilvasoftware.apivalidator.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

@ConfigurationProperties(prefix = "external-apis")
public class ExternalApisProperties {

    private List<ExternalApiConfig> configs = new ArrayList<>();

    public List<ExternalApiConfig> getConfigs() {
        return configs;
    }

    public void setConfigs(List<ExternalApiConfig> configs) {
        this.configs = configs;
    }

    public static class ExternalApiConfig {
        private String name;
        private String method;
        private String url;
        private Integer expectedStatus;
        private Long timeoutMs;
        private AuthConfig auth;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getMethod() { return method; }
        public void setMethod(String method) { this.method = method; }
        public String getUrl() { return url; }
        public void setUrl(String url) { this.url = url; }
        public Integer getExpectedStatus() { return expectedStatus; }
        public void setExpectedStatus(Integer expectedStatus) { this.expectedStatus = expectedStatus; }
        public Long getTimeoutMs() { return timeoutMs; }
        public void setTimeoutMs(Long timeoutMs) { this.timeoutMs = timeoutMs; }
        public AuthConfig getAuth() { return auth; }
        public void setAuth(AuthConfig auth) { this.auth = auth; }
    }

    public static class AuthConfig {
        private AuthType type = AuthType.NONE;
        private String tokenUrl;
        private Integer expectedStatus;
        private String clientId;
        private String clientSecret;
        private String grantType;
        private String scope;
        private String staticToken;
        private String username;
        private String password;

        public AuthType getType() { return type; }
        public void setType(AuthType type) { this.type = type; }
        public String getTokenUrl() { return tokenUrl; }
        public void setTokenUrl(String tokenUrl) { this.tokenUrl = tokenUrl; }
        public Integer getExpectedStatus() { return expectedStatus; }
        public void setExpectedStatus(Integer expectedStatus) { this.expectedStatus = expectedStatus; }
        public String getClientId() { return clientId; }
        public void setClientId(String clientId) { this.clientId = clientId; }
        public String getClientSecret() { return clientSecret; }
        public void setClientSecret(String clientSecret) { this.clientSecret = clientSecret; }
        public String getGrantType() { return grantType; }
        public void setGrantType(String grantType) { this.grantType = grantType; }
        public String getScope() { return scope; }
        public void setScope(String scope) { this.scope = scope; }
        public String getStaticToken() { return staticToken; }
        public void setStaticToken(String staticToken) { this.staticToken = staticToken; }
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }

    public enum AuthType {
        NONE,
        OAUTH2_CLIENT_CREDENTIALS,
        STATIC_BEARER,
        BASIC
    }
}
