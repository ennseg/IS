package ru.itmo.is.lab1.exception;

import java.util.Map;

public class AppException extends RuntimeException {
    private final int status;
    private final Map<String, String> errors;

    public AppException(int status, String message) {
        this(status, message, Map.of());
    }

    public AppException(int status, String message, Map<String, String> errors) {
        super(message);
        this.status = status;
        this.errors = errors;
    }

    public int getStatus() {
        return status;
    }

    public Map<String, String> getErrors() {
        return errors;
    }
}
