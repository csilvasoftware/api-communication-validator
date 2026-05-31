package com.csilvasoftware.apivalidator.metrics;

import com.csilvasoftware.apivalidator.service.ExternalApiValidatorService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "api-validator.scheduler", name = "enabled", havingValue = "true", matchIfMissing = true)
public class ExternalApiMetricsScheduler {

    private final ExternalApiValidatorService validatorService;

    public ExternalApiMetricsScheduler(ExternalApiValidatorService validatorService) {
        this.validatorService = validatorService;
    }

    @Scheduled(
            initialDelayString = "${api-validator.scheduler.initial-delay-ms:5000}",
            fixedDelayString = "${api-validator.scheduler.fixed-delay-ms:30000}"
    )
    public void collectMetrics() {
        validatorService.validateAll();
    }
}
