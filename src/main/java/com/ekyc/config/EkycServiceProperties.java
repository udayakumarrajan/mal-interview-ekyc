package com.ekyc.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "ekyc")
public class EkycServiceProperties {

    private Services services = new Services();
    private Retry retry = new Retry();

    public Services getServices() {
        return services;
    }

    public void setServices(Services services) {
        this.services = services;
    }

    public Retry getRetry() {
        return retry;
    }

    public void setRetry(Retry retry) {
        this.retry = retry;
    }

    public static class Services {
        private ServiceConfig document = new ServiceConfig();
        private ServiceConfig biometric = new ServiceConfig();
        private ServiceConfig address = new ServiceConfig();
        private ServiceConfig sanctions = new ServiceConfig();

        public ServiceConfig getDocument() {
            return document;
        }

        public void setDocument(ServiceConfig document) {
            this.document = document;
        }

        public ServiceConfig getBiometric() {
            return biometric;
        }

        public void setBiometric(ServiceConfig biometric) {
            this.biometric = biometric;
        }

        public ServiceConfig getAddress() {
            return address;
        }

        public void setAddress(ServiceConfig address) {
            this.address = address;
        }

        public ServiceConfig getSanctions() {
            return sanctions;
        }

        public void setSanctions(ServiceConfig sanctions) {
            this.sanctions = sanctions;
        }
    }

    public static class ServiceConfig {
        private String baseUrl = "http://localhost:8081";
        private int timeoutMs = 5000;
        private String path = "/api/v1/verify-document";

        public String getBaseUrl() {
            return baseUrl;
        }

        public void setBaseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
        }

        public int getTimeoutMs() {
            return timeoutMs;
        }

        public void setTimeoutMs(int timeoutMs) {
            this.timeoutMs = timeoutMs;
        }

        public String getPath() {
            return path;
        }

        public void setPath(String path) {
            this.path = path;
        }
    }

    public static class Retry {
        private int maxAttempts = 3;
        private long initialDelayMs = 1000;
        private double multiplier = 2;
        private long maxDelayMs = 4000;

        public int getMaxAttempts() {
            return maxAttempts;
        }

        public void setMaxAttempts(int maxAttempts) {
            this.maxAttempts = maxAttempts;
        }

        public long getInitialDelayMs() {
            return initialDelayMs;
        }

        public void setInitialDelayMs(long initialDelayMs) {
            this.initialDelayMs = initialDelayMs;
        }

        public double getMultiplier() {
            return multiplier;
        }

        public void setMultiplier(double multiplier) {
            this.multiplier = multiplier;
        }

        public long getMaxDelayMs() {
            return maxDelayMs;
        }

        public void setMaxDelayMs(long maxDelayMs) {
            this.maxDelayMs = maxDelayMs;
        }
    }
}
