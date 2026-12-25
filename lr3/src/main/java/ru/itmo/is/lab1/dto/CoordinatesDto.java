package ru.itmo.is.lab1.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import ru.itmo.is.lab1.entity.Coordinates;

public class CoordinatesDto {
    public Long id;

    @NotNull(message = "X обязателен")
    @DecimalMin(value = "-512", inclusive = false, message = "X должен быть больше -512")
    public Double x;

    @NotNull(message = "Y обязателен")
    @DecimalMin(value = "-911", inclusive = false, message = "Y должен быть больше -911")
    public Float y;

    public static CoordinatesDto from(Coordinates c) {
        CoordinatesDto d = new CoordinatesDto();
        d.id = c.getId();
        d.x = c.getX();
        d.y = c.getY();
        return d;
    }

    public Coordinates toEntity() {
        Coordinates c = new Coordinates();
        c.setX(x);
        c.setY(y);
        return c;
    }
}
