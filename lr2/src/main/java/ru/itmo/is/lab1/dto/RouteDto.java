package ru.itmo.is.lab1.dto;

import java.time.LocalDateTime;
import java.util.Arrays;

import ru.itmo.is.lab1.entity.Route;

public class RouteDto {
    public long id;
    public long version;
    public String name;
    public CoordinatesDto coordinates;
    public LocalDateTime creationDate;
    public LocationDto from;
    public LocationDto to;
    public int distance;
    public Integer rating;

    public static RouteDto from(Route r) {
        RouteDto d = new RouteDto();
        d.id = r.getId();
        d.version = r.getVersion();
        d.name = r.getName();
        d.coordinates = CoordinatesDto.from(r.getCoordinates());
        d.creationDate = r.getCreationDate();
        d.from = LocationDto.from(r.getFrom());
        d.to = LocationDto.from(r.getTo());
        d.distance = r.getDistance();
        d.rating = r.getRating();
        return d;
    }

    public static RouteDto[] from(Route[] routes) {
        if (routes == null) return new RouteDto[0];
        return Arrays.stream(routes)
                .map(RouteDto::from)
                .toArray(RouteDto[]::new);
    }
}
