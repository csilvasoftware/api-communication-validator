package com.csilvasoftware.apivalidator.service;

public class ExternalApiNotFoundException extends RuntimeException {
    public ExternalApiNotFoundException(String message) {
        super(message);
    }
}
