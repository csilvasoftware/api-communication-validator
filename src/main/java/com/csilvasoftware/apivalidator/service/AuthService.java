package com.csilvasoftware.apivalidator.service;

import com.csilvasoftware.apivalidator.dto.AuthResult;
import com.csilvasoftware.apivalidator.dto.AuthValidationResult;
import com.csilvasoftware.apivalidator.dto.TokenResponse;
import com.csilvasoftware.apivalidator.properties.ExternalApisProperties;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;

@Service
public class AuthService {

    private final RestClient.Builder restClientBuilder;
    private final RequestFactoryProvider requestFactoryProvider;

    public AuthService(RestClient.Builder restClientBuilder, RequestFactoryProvider requestFactoryProvider) {
        this.restClientBuilder = restClientBuilder;
        this.requestFactoryProvider = requestFactoryProvider;
    }

    public AuthResult resolveAuthHeaders(ExternalApisProperties.AuthConfig auth, Long timeoutMs) {
        if (auth == null || auth.getType() == null || auth.getType() == ExternalApisProperties.AuthType.NONE) {
            return AuthResult.noAuth();
        }

        return switch (auth.getType()) {
            case OAUTH2_CLIENT_CREDENTIALS -> getClientCredentialsToken(auth, timeoutMs);
            case STATIC_BEARER -> staticBearer(auth);
            case BASIC -> basic(auth);
            case NONE -> AuthResult.noAuth();
        };
    }

    private AuthResult staticBearer(ExternalApisProperties.AuthConfig auth) {
        if (auth.getStaticToken() == null || auth.getStaticToken().isBlank()) {
            return AuthResult.failure(new AuthValidationResult("STATIC_BEARER", null, null, null, false, "staticToken is empty"));
        }

        return AuthResult.success(
                Map.of(HttpHeaders.AUTHORIZATION, "Bearer " + auth.getStaticToken()),
                new AuthValidationResult("STATIC_BEARER", null, null, null, true, null)
        );
    }

    private AuthResult basic(ExternalApisProperties.AuthConfig auth) {
        if (auth.getUsername() == null || auth.getPassword() == null) {
            return AuthResult.failure(new AuthValidationResult("BASIC", null, null, null, false, "username or password is empty"));
        }

        String rawCredentials = auth.getUsername() + ":" + auth.getPassword();
        String encodedCredentials = Base64.getEncoder().encodeToString(rawCredentials.getBytes(StandardCharsets.UTF_8));

        return AuthResult.success(
                Map.of(HttpHeaders.AUTHORIZATION, "Basic " + encodedCredentials),
                new AuthValidationResult("BASIC", null, null, null, true, null)
        );
    }

    private AuthResult getClientCredentialsToken(ExternalApisProperties.AuthConfig auth, Long timeoutMs) {
        long start = System.currentTimeMillis();

        try {
            RestClient restClient = restClientBuilder
                    .requestFactory(requestFactoryProvider.create(timeoutMs))
                    .build();

            MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
            body.add("grant_type", auth.getGrantType() != null ? auth.getGrantType() : "client_credentials");

            if (auth.getScope() != null && !auth.getScope().isBlank()) {
                body.add("scope", auth.getScope());
            }

            String basicAuth = Base64.getEncoder().encodeToString(
                    (auth.getClientId() + ":" + auth.getClientSecret()).getBytes(StandardCharsets.UTF_8)
            );

            ResponseEntity<TokenResponse> response = restClient.post()
                    .uri(auth.getTokenUrl())
                    .header(HttpHeaders.AUTHORIZATION, "Basic " + basicAuth)
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(body)
                    .exchange((request, clientResponse) -> {
                        TokenResponse tokenResponse = null;
                        if (clientResponse.getStatusCode().is2xxSuccessful()) {
                            tokenResponse = clientResponse.bodyTo(TokenResponse.class);
                        }
                        return ResponseEntity.status(clientResponse.getStatusCode()).body(tokenResponse);
                    });

            int actualStatus = response.getStatusCode().value();
            int expectedStatus = auth.getExpectedStatus() != null ? auth.getExpectedStatus() : 200;
            boolean success = actualStatus == expectedStatus
                    && response.getBody() != null
                    && response.getBody().accessToken() != null
                    && !response.getBody().accessToken().isBlank();

            AuthValidationResult validation = new AuthValidationResult(
                    auth.getType().name(),
                    auth.getTokenUrl(),
                    expectedStatus,
                    actualStatus,
                    success,
                    success ? null : "Token not returned or unexpected status"
            );

            if (!success) {
                return AuthResult.failure(validation);
            }

            return AuthResult.success(
                    Map.of(HttpHeaders.AUTHORIZATION, "Bearer " + response.getBody().accessToken()),
                    validation
            );

        } catch (Exception exception) {
            return AuthResult.failure(new AuthValidationResult(
                    auth.getType().name(),
                    auth.getTokenUrl(),
                    auth.getExpectedStatus() != null ? auth.getExpectedStatus() : 200,
                    null,
                    false,
                    exception.getMessage()
            ));
        }
    }
}
