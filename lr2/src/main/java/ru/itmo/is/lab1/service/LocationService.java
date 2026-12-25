package ru.itmo.is.lab1.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.List;
import ru.itmo.is.lab1.dto.LocationDto;
import ru.itmo.is.lab1.entity.Location;
import ru.itmo.is.lab1.exception.AppException;
import ru.itmo.is.lab1.repository.LocationRepository;
import ru.itmo.is.lab1.repository.RouteRepository;

@ApplicationScoped
public class LocationService {
    @Inject UniqueValues unique;

    @Inject
    LocationRepository locations;

    @Inject
    RouteRepository routes;

    @Inject
    Event<ChangeEvent> events;

    public List<LocationDto> all() {
        return locations.findAll().stream().map(LocationDto::from).toList();
    }

    @Transactional
    public LocationDto create(LocationDto d) {
        Location loc = d.toEntity();
        unique.location(loc.getName());
        locations.save(loc);
        events.fire(new ChangeEvent("location"));
        return LocationDto.from(loc);
    }

    @Transactional
    public void delete(long id) {
        unique.lock();
        Location loc = locations.find(id);
        if (loc == null) {
            throw new AppException(404, "Локация с id " + id + " не найдена");
        }
        long cnt = routes.countByLocation(id);
        if (cnt > 0) {
            throw new AppException(409, "Нельзя удалить локацию \"" + loc.getName() + "\" (id " + id
                    + "): она используется в маршрутах (" + cnt + " шт.). Сначала удалите или измените эти маршруты.");
        }
        locations.delete(loc);
        events.fire(new ChangeEvent("location"));
    }
}
