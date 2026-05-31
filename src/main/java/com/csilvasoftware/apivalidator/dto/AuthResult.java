package com.csilvasoftware.apivalidator.dto;

import java.util.Map;

public record AuthResult(
        boolean success,
        Map<String, String> headers,
        AuthValidationResult validation
) {
    public static AuthResult noAuth() {
        return new AuthResult(
                true,
                Map.of(),
                new AuthValidationResult("NONE", null, null, null, true, null)
        );
    }

    public static AuthResult success(Map<String, String> headers, AuthValidationResult validation) {
        return new AuthResult(true, headers, validation);
    }

    public static AuthResult failure(AuthValidationResult validation) {
        return new AuthResult(false, Map.of(), validation);
    }
}
