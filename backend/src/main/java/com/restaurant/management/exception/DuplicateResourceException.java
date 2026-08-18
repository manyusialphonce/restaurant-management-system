package com.restaurant.management.exception;

/** Thrown when attempting to create a resource that already exists (e.g. duplicate username). Mapped to HTTP 409. */
public class DuplicateResourceException extends RuntimeException {
    public DuplicateResourceException(String message) {
        super(message);
    }
}
