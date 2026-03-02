package com.ekyc.exception;

/**
 * Thrown when the external service returns 4xx (except 429).
 * Not retryable.
 */
public class ClientErrorException extends RuntimeException {

    public ClientErrorException(String message) {
        super(message);
    }
}
