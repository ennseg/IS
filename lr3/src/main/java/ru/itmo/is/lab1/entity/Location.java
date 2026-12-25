package ru.itmo.is.lab1.entity;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class Location {
    private Long id;

    @NotNull(message = "X обязателен")
    private Float x;

    @NotNull(message = "Y обязателен")
    private Double y;

    @NotBlank(message = "Название не может быть пустым")
    private String name;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Float getX() {
        return x;
    }

    public void setX(Float x) {
        this.x = x;
    }

    public Double getY() {
        return y;
    }

    public void setY(Double y) {
        this.y = y;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
