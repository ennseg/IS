package ru.itmo.is.lab1.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import ru.itmo.is.lab1.entity.Location;

public class LocationDto {
    public Long id;

    @NotNull(message = "X обязателен")
    public Float x;

    @NotNull(message = "Y обязателен")
    public Double y;

    @NotBlank(message = "Название не может быть пустым")
    public String name;

    public static LocationDto from(Location loc) {
        LocationDto d = new LocationDto();
        d.id = loc.getId();
        d.x = loc.getX();
        d.y = loc.getY();
        d.name = loc.getName();
        return d;
    }

    public Location toEntity() {
        Location loc = new Location();
        loc.setX(x);
        loc.setY(y);
        loc.setName(name);
        return loc;
    }
}
