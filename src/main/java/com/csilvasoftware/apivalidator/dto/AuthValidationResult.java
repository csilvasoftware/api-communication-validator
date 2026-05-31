package com.csilvasoftware.apivalidator.dto;

public record AuthValidationResult(
        String type,
        String tokenUrl,
        Integer expectedStatus,
        Integer actualStatus,
        Boolean success,
        String error
) {}
