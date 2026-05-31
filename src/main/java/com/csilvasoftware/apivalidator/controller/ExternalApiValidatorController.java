package com.csilvasoftware.apivalidator.controller;

import com.csilvasoftware.apivalidator.dto.ApiValidationResult;
import com.csilvasoftware.apivalidator.service.ExternalApiValidatorService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/validations")
public class ExternalApiValidatorController {

    private final ExternalApiValidatorService service;

    public ExternalApiValidatorController(ExternalApiValidatorService service) {
        this.service = service;
    }

    @GetMapping
    public List<ApiValidationResult> validateAll() {
        return service.validateAll();
    }

    @GetMapping("/{name}")
    public ApiValidationResult validateByName(@PathVariable String name) {
        return service.validateByName(name);
    }
}
