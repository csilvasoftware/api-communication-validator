package com.csilvasoftware.apivalidator.service;

import com.csilvasoftware.apivalidator.dto.ApiValidationResult;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

import java.util.List;

@Component("externalApis")
public class ExternalApisHealthIndicator implements HealthIndicator {

    private final ExternalApiValidatorService validatorService;

    public ExternalApisHealthIndicator(ExternalApiValidatorService validatorService) {
        this.validatorService = validatorService;
    }

    @Override
    public Health health() {
        List<ApiValidationResult> results = validatorService.validateAll();
        boolean allApisAreUp = results.stream().allMatch(ApiValidationResult::success);

        Health.Builder builder = allApisAreUp ? Health.up() : Health.down();

        results.forEach(result -> builder.withDetail(result.name(), result));

        return builder.build();
    }
}
