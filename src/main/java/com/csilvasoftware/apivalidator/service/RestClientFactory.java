package com.csilvasoftware.apivalidator.service;

import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class RestClientFactory {

    private final RestClient.Builder restClientBuilder;

    public RestClientFactory(RestClient.Builder restClientBuilder) {
        this.restClientBuilder = restClientBuilder;
    }

    public RestClient create(Long timeoutMs) {
        return restClientBuilder
                .clone()
                .requestFactory(requestFactory(timeoutMs))
                .build();
    }

    private ClientHttpRequestFactory requestFactory(Long timeoutMs) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        int timeout = timeoutMs != null ? timeoutMs.intValue() : 3000;
        factory.setConnectTimeout(timeout);
        factory.setReadTimeout(timeout);
        return factory;
    }
}
