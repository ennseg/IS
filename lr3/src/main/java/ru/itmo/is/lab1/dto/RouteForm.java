package ru.itmo.is.lab1.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;



public class RouteForm {
    public Long version;
    @NotBlank(message = "Название не может быть пустым")
    public String name;

    public Long coordinatesId;

    @Valid
    public CoordinatesDto coordinates;

    public Long fromId;

    @Valid
    public LocationDto from;

    public Long toId;

    @Valid
    public LocationDto to;

    @NotNull(message = "Дистанция обязательна")
    @Min(value = 2, message = "Дистанция должна быть больше 1")
    public Integer distance;

    @NotNull(message = "Рейтинг обязателен")
    @Min(value = 1, message = "Рейтинг должен быть больше 0")
    public Integer rating;
}
