package com.csilvasoftware.apivalidator.service;

import com.csilvasoftware.apivalidator.dto.ApiValidationResult;
import com.csilvasoftware.apivalidator.dto.AuthResult;
import com.csilvasoftware.apivalidator.metrics.ExternalApiMetricsService;
import com.csilvasoftware.apivalidator.properties.ExternalApisProperties;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class ExternalApiValidatorService {

    private final ExternalApisProperties properties;
    private final AuthService authService;
    private final RestClient.Builder restClientBuilder;
    private final RequestFactoryProvider requestFactoryProvider;
    private final ExternalApiMetricsService metricsService;

    public ExternalApiValidatorService(
            ExternalApisProperties properties,
            AuthService authService,
            RestClient.Builder restClientBuilder,
            RequestFactoryProvider requestFactoryProvider,
            ExternalApiMetricsService metricsService
    ) {
        this.properties = properties;
        this.authService = authService;
        this.restClientBuilder = restClientBuilder;
        this.requestFactoryProvider = requestFactoryProvider;
        this.metricsService = metricsService;
    }

    public List<ApiValidationResult> validateAll() {
        return properties.getConfigs().stream()
                .map(this::validate)
                .toList();
    }

    public ApiValidationResult validateByName(String name) {
        return properties.getConfigs().stream()
                .filter(config -> config.getName().equalsIgnoreCase(name))
                .findFirst()
                .map(this::validate)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "API not found: " + name));
    }

    public ApiValidationResult validate(ExternalApisProperties.ExternalApiConfig config) {
        long start = System.currentTimeMillis();

        AuthResult authResult = authService.resolveAuthHeaders(config.getAuth(), config.getTimeoutMs());

        if (!authResult.success()) {
            long duration = System.currentTimeMillis() - start;
            return record(new ApiValidationResult(
                    config.getName(),
                    config.getUrl(),
                    config.getExpectedStatus(),
                    null,
                    duration,
                    false,
                    authResult.validation(),
                    "Authentication failed"
            ));
        }

        try {
            RestClient restClient = restClientBuilder
                    .requestFactory(requestFactoryProvider.create(config.getTimeoutMs()))
                    .build();

            ResponseEntity<String> response = restClient
                    .method(HttpMethod.valueOf(config.getMethod()))
                    .uri(config.getUrl())
                    .headers(headers -> authResult.headers().forEach(headers::add))
                    .exchange((request, clientResponse) -> ResponseEntity
                            .status(clientResponse.getStatusCode())
                            .body(clientResponse.bodyTo(String.class))
                    );

            long duration = System.currentTimeMillis() - start;
            int actualStatus = response.getStatusCode().value();
            boolean success = actualStatus == config.getExpectedStatus();

            return record(new ApiValidationResult(
                    config.getName(),
                    config.getUrl(),
                    config.getExpectedStatus(),
                    actualStatus,
                    duration,
                    success,
                    authResult.validation(),
                    null
            ));

        } catch (Exception exception) {
            long duration = System.currentTimeMillis() - start;
            return record(new ApiValidationResult(
                    config.getName(),
                    config.getUrl(),
                    config.getExpectedStatus(),
                    null,
                    duration,
                    false,
                    authResult.validation(),
                    exception.getMessage()
            ));
        }
    }

    private ApiValidationResult record(ApiValidationResult result) {
        metricsService.record(result);
        return result;
    }
}
