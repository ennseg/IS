package ru.itmo.is.lab1.rest;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.ElementKind;
import jakarta.validation.Path;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import ru.itmo.is.lab1.dto.ErrorDto;

@Provider
public class ValidationExceptionMapper implements ExceptionMapper<ConstraintViolationException> {
    @Override
    public Response toResponse(ConstraintViolationException e) {
        Map<String, String> errors = new LinkedHashMap<>();
        for (ConstraintViolation<?> v : e.getConstraintViolations()) {
            errors.putIfAbsent(fieldOf(v.getPropertyPath()), v.getMessage());
        }
        return Response.status(Response.Status.BAD_REQUEST)
                .type(MediaType.APPLICATION_JSON)
                .entity(new ErrorDto("Ошибка валидации", errors))
                .build();
    }

    private String fieldOf(Path path) {
        List<String> parts = new ArrayList<>();
        for (Path.Node n : path) {
            if (n.getKind() == ElementKind.PROPERTY) {
                parts.add(n.getName());
            }
        }
        return String.join(".", parts);
    }
}
