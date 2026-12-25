package ru.itmo.is.lab1.service;

import java.time.LocalDateTime;
import ru.itmo.is.lab1.entity.Coordinates;
import ru.itmo.is.lab1.entity.Location;
import ru.itmo.is.lab1.entity.Route;

class TestData {
    static Coordinates coordinates(long id) {
        Coordinates c = new Coordinates();
        c.setId(id);
        c.setX(1.0);
        c.setY(2f);
        return c;
    }

    static Location location(long id, String name) {
        Location loc = new Location();
        loc.setId(id);
        loc.setX(1f);
        loc.setY(2.0);
        loc.setName(name);
        return loc;
    }

    static Route route(long id, String name, int distance, int rating) {
        Route r = new Route();
        r.setId(id);
        r.setName(name);
        r.setCoordinates(coordinates(1));
        r.setCreationDate(LocalDateTime.of(2026, 1, 1, 0, 0).plusDays(id));
        r.setFrom(location(1, "A"));
        r.setTo(location(2, "B"));
        r.setDistance(distance);
        r.setRating(rating);
        return r;
    }
}
