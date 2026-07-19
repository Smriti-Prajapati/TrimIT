package com.trimit.app.exception;

public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public static ResourceNotFoundException forUrl(String shortCode) {
        return new ResourceNotFoundException("URL not found: " + shortCode);
    }

    public static ResourceNotFoundException forUser(String identifier) {
        return new ResourceNotFoundException("User not found: " + identifier);
    }
}
