package com.ekyc.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    public static final String DOCUMENT_REST_CLIENT = "documentRestClient";
    public static final String BIOMETRIC_REST_CLIENT = "biometricRestClient";
    public static final String ADDRESS_REST_CLIENT = "addressRestClient";
    public static final String SANCTIONS_REST_CLIENT = "sanctionsRestClient";

    @Bean(DOCUMENT_REST_CLIENT)
    public RestClient documentVerificationRestClient(EkycServiceProperties properties) {
        return restClientFor(properties.getServices().getDocument());
    }

    @Bean(BIOMETRIC_REST_CLIENT)
    public RestClient biometricRestClient(EkycServiceProperties properties) {
        return restClientFor(properties.getServices().getBiometric());
    }

    @Bean(ADDRESS_REST_CLIENT)
    public RestClient addressVerificationRestClient(EkycServiceProperties properties) {
        return restClientFor(properties.getServices().getAddress());
    }

    @Bean(SANCTIONS_REST_CLIENT)
    public RestClient sanctionsRestClient(EkycServiceProperties properties) {
        return restClientFor(properties.getServices().getSanctions());
    }

    private static RestClient restClientFor(EkycServiceProperties.ServiceConfig config) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(java.time.Duration.ofMillis(config.getTimeoutMs()));
        factory.setReadTimeout(java.time.Duration.ofMillis(config.getTimeoutMs()));
        return RestClient.builder()
                .baseUrl(config.getBaseUrl())
                .requestFactory(factory)
                .build();
    }
}
