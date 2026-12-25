package ru.itmo.is.lab1.entity;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public class Route {
    private long id;
    private long version;

    public long getVersion() { return version; }
    public void setVersion(long version) { this.version = version; }

    @NotBlank(message = "Название не может быть пустым")
    private String name;

    @NotNull(message = "Координаты обязательны")
    private Coordinates coordinates;

    @NotNull
    private LocalDateTime creationDate;

    @NotNull(message = "Начальная локация обязательна")
    private Location from;

    @NotNull(message = "Конечная локация обязательна")
    private Location to;

    @Min(value = 2, message = "Дистанция должна быть больше 1")
    private int distance;

    @NotNull(message = "Рейтинг обязателен")
    @Min(value = 1, message = "Рейтинг должен быть больше 0")
    private Integer rating;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Coordinates getCoordinates() {
        return coordinates;
    }

    public void setCoordinates(Coordinates coordinates) {
        this.coordinates = coordinates;
    }

    public LocalDateTime getCreationDate() {
        return creationDate;
    }

    public void setCreationDate(LocalDateTime creationDate) {
        this.creationDate = creationDate;
    }

    public Location getFrom() {
        return from;
    }

    public void setFrom(Location from) {
        this.from = from;
    }

    public Location getTo() {
        return to;
    }

    public void setTo(Location to) {
        this.to = to;
    }

    public int getDistance() {
        return distance;
    }

    public void setDistance(int distance) {
        this.distance = distance;
    }

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }
}
