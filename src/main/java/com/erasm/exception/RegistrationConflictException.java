package com.erasm.exception;

public class RegistrationConflictException extends IllegalArgumentException {
    public RegistrationConflictException(String message) {
        super(message);
    }
}
