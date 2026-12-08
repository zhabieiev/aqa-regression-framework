package com.aqa.jhipster.contract.consumer;

/**
 * Typed outcome the consumer client raises when the provider answers 401.
 */
public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException(final String message) {
        super(message);
    }
}
