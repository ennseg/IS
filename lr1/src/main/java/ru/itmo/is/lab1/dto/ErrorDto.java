package ru.itmo.is.lab1.dto;

import java.util.Map;

public class ErrorDto {
    public String message;
    public Map<String, String> errors;

    public ErrorDto(String message, Map<String, String> errors) {
        this.message = message;
        this.errors = errors;
    }
}
