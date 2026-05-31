package com.csilvasoftware.apivalidator.service;

import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;

@Component
public class RequestFactoryProvider {

    private static final int DEFAULT_TIMEOUT_MS = 3000;

    public ClientHttpRequestFactory create(Long timeoutMs) {
        int timeout = timeoutMs != null ? timeoutMs.intValue() : DEFAULT_TIMEOUT_MS;

        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(timeout);
        factory.setReadTimeout(timeout);
        return factory;
    }
}
