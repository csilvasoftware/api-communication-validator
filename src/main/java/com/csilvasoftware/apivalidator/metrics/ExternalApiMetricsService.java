package com.csilvasoftware.apivalidator.metrics;

import com.csilvasoftware.apivalidator.dto.ApiValidationResult;
import com.csilvasoftware.apivalidator.dto.AuthValidationResult;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Tags;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class ExternalApiMetricsService {

    private final MeterRegistry meterRegistry;

    private final Map<String, AtomicInteger> apiUpGauges = new ConcurrentHashMap<>();
    private final Map<String, AtomicInteger> apiStatusCodeGauges = new ConcurrentHashMap<>();
    private final Map<String, AtomicInteger> apiResponseTimeGauges = new ConcurrentHashMap<>();
    private final Map<String, AtomicInteger> authUpGauges = new ConcurrentHashMap<>();
    private final Map<String, AtomicInteger> authStatusCodeGauges = new ConcurrentHashMap<>();

    public ExternalApiMetricsService(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
    }

    public void record(ApiValidationResult result) {
        String api = sanitize(result.name());
        String authType = result.auth() != null && result.auth().type() != null
                ? result.auth().type()
                : "UNKNOWN";
        String outcome = Boolean.TRUE.equals(result.success()) ? "success" : "failure";

        Tags apiTags = Tags.of("api", api, "authType", authType);

        gauge("external_api_up", apiTags, apiUpGauges, api)
                .set(Boolean.TRUE.equals(result.success()) ? 1 : 0);

        gauge("external_api_status_code", apiTags, apiStatusCodeGauges, api)
                .set(result.actualStatus() != null ? result.actualStatus() : 0);

        gauge("external_api_response_time_milliseconds", apiTags, apiResponseTimeGauges, api)
                .set(result.responseTimeMs() != null ? result.responseTimeMs().intValue() : 0);

        Counter.builder("external_api_validation_total")
                .description("Total number of external API validations")
                .tags(apiTags.and("outcome", outcome))
                .register(meterRegistry)
                .increment();

        if (result.responseTimeMs() != null) {
            Timer.builder("external_api_validation_duration")
                    .description("External API validation duration")
                    .tags(apiTags.and("outcome", outcome))
                    .register(meterRegistry)
                    .record(result.responseTimeMs(), TimeUnit.MILLISECONDS);
        }

        recordAuth(api, result.auth());
    }

    private void recordAuth(String api, AuthValidationResult auth) {
        if (auth == null) {
            return;
        }

        String authType = auth.type() != null ? auth.type() : "UNKNOWN";
        Tags authTags = Tags.of("api", api, "authType", authType);

        gauge("external_api_auth_up", authTags, authUpGauges, api)
                .set(Boolean.TRUE.equals(auth.success()) ? 1 : 0);

        gauge("external_api_auth_status_code", authTags, authStatusCodeGauges, api)
                .set(auth.actualStatus() != null ? auth.actualStatus() : 0);
    }

    private AtomicInteger gauge(
            String metricName,
            Tags tags,
            Map<String, AtomicInteger> gauges,
            String api
    ) {
        String key = metricName + ":" + api + ":" + tags.stream().toList();

        return gauges.computeIfAbsent(key, ignored -> {
            AtomicInteger value = new AtomicInteger(0);
            Gauge.builder(metricName, value, AtomicInteger::get)
                    .description(description(metricName))
                    .tags(tags)
                    .register(meterRegistry);
            return value;
        });
    }

    private String description(String metricName) {
        return switch (metricName) {
            case "external_api_up" -> "1 when the external API validation succeeds, otherwise 0";
            case "external_api_status_code" -> "Last HTTP status code returned by the external API";
            case "external_api_response_time_milliseconds" -> "Last external API response time in milliseconds";
            case "external_api_auth_up" -> "1 when the authentication step succeeds, otherwise 0";
            case "external_api_auth_status_code" -> "Last HTTP status code returned by the authentication endpoint";
            default -> metricName;
        };
    }

    private String sanitize(String value) {
        if (value == null || value.isBlank()) {
            return "unknown";
        }
        return value.trim().toLowerCase().replaceAll("[^a-z0-9_-]", "-");
    }
}
