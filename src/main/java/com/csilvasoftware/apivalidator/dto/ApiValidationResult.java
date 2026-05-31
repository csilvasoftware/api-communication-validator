package com.csilvasoftware.apivalidator.dto;

public record ApiValidationResult(
        String name,
        String url,
        Integer expectedStatus,
        Integer actualStatus,
        Long responseTimeMs,
        Boolean success,
        AuthValidationResult auth,
        String error
) {}
