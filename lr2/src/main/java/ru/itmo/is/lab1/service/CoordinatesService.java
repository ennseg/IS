package ru.itmo.is.lab1.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.List;
import ru.itmo.is.lab1.dto.CoordinatesDto;
import ru.itmo.is.lab1.entity.Coordinates;
import ru.itmo.is.lab1.exception.AppException;
import ru.itmo.is.lab1.repository.CoordinatesRepository;
import ru.itmo.is.lab1.repository.RouteRepository;

@ApplicationScoped
public class CoordinatesService {
    @Inject UniqueValues unique;

    @Inject
    CoordinatesRepository coords;

    @Inject
    RouteRepository routes;

    @Inject
    Event<ChangeEvent> events;

    public List<CoordinatesDto> all() {
        return coords.findAll().stream().map(CoordinatesDto::from).toList();
    }

    @Transactional
    public CoordinatesDto create(CoordinatesDto d) {
        Coordinates c = d.toEntity();
        unique.coordinates(c.getX(), c.getY());
        coords.save(c);
        events.fire(new ChangeEvent("coordinates"));
        return CoordinatesDto.from(c);
    }

    @Transactional
    public void delete(long id) {
        unique.lock();
        Coordinates c = coords.find(id);
        if (c == null) {
            throw new AppException(404, "Координаты с id " + id + " не найдены");
        }
        long cnt = routes.countByCoordinates(id);
        if (cnt > 0) {
            throw new AppException(409, "Нельзя удалить координаты с id " + id
                    + ": они используются в маршрутах (" + cnt + " шт.). Сначала удалите или измените эти маршруты.");
        }
        coords.delete(c);
        events.fire(new ChangeEvent("coordinates"));
    }
}
