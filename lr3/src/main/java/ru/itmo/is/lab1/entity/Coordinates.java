package ru.itmo.is.lab1.entity;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

public class Coordinates {
    private Long id;

    @NotNull(message = "X обязателен")
    @DecimalMin(value = "-512", inclusive = false, message = "X должен быть больше -512")
    private Double x;

    @DecimalMin(value = "-911", inclusive = false, message = "Y должен быть больше -911")
    private float y;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Double getX() {
        return x;
    }

    public void setX(Double x) {
        this.x = x;
    }

    public float getY() {
        return y;
    }

    public void setY(float y) {
        this.y = y;
    }
}
