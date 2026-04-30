package com.smartship.backend.packages.domain.exception;

public class InvalidPackageStateException extends RuntimeException {
    public InvalidPackageStateException(String message) {
        super(message);
    }
}
