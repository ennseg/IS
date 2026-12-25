package ru.itmo.is.lab1.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import ru.itmo.is.lab1.dto.CoordinatesDto;
import ru.itmo.is.lab1.dto.LocationDto;
import ru.itmo.is.lab1.dto.PageDto;
import ru.itmo.is.lab1.dto.RouteDto;
import ru.itmo.is.lab1.dto.RouteForm;
import ru.itmo.is.lab1.entity.Coordinates;
import ru.itmo.is.lab1.entity.Location;
import ru.itmo.is.lab1.entity.Route;
import ru.itmo.is.lab1.exception.AppException;
import ru.itmo.is.lab1.repository.CoordinatesRepository;
import ru.itmo.is.lab1.repository.LocationRepository;
import ru.itmo.is.lab1.repository.RouteRepository;

@ApplicationScoped
public class RouteService {
    static final Set<String> SORT_FIELDS = Set.of(
            "id", "name", "coordinates.x", "coordinates.y", "creationDate",
            "from.x", "from.y", "from.name", "to.x", "to.y", "to.name", "distance", "rating");
    static final Set<String> FILTER_FIELDS = Set.of("name", "from.name", "to.name");

    @Inject
    RouteRepository routes;

    @Inject
    CoordinatesRepository coords;

    @Inject
    LocationRepository locations;

    @Inject
    Event<ChangeEvent> events;

    public PageDto page(int page, int size, String sort, String dir, String filterField, String filter) {
        if (page < 0 || size < 1 || size > 100) {
            throw new AppException(400, "Неверные параметры пагинации");
        }
        if (!SORT_FIELDS.contains(sort)) {
            throw new AppException(400, "Нельзя сортировать по полю " + sort);
        }
        if (!FILTER_FIELDS.contains(filterField)) {
            throw new AppException(400, "Нельзя фильтровать по полю " + filterField);
        }
        List<RouteDto> items = routes.page(filterField, filter, sort, !"desc".equals(dir), page * size, size)
                .stream()
                .map(RouteDto::from)
                .toList();
        return new PageDto(items, routes.count(filterField, filter));
    }

    public RouteDto get(long id) {
        return RouteDto.from(find(id));
    }

    @Transactional
    public RouteDto create(RouteForm f) {
        Route r = new Route();
        r.setCreationDate(LocalDateTime.now().truncatedTo(ChronoUnit.MICROS));
        fill(r, f);
        routes.save(r);
        events.fire(new ChangeEvent("route"));
        return RouteDto.from(r);
    }

    @Transactional
    public RouteDto update(long id, RouteForm f) {
        Route r = find(id);
        fill(r, f);
        events.fire(new ChangeEvent("route"));
        return RouteDto.from(r);
    }

    @Transactional
    public void delete(long id) {
        routes.delete(find(id));
        events.fire(new ChangeEvent("route"));
    }

    private Route find(long id) {
        Route r = routes.find(id);
        if (r == null) {
            throw new AppException(404, "Маршрут с id " + id + " не найден");
        }
        return r;
    }

    private void fill(Route r, RouteForm f) {
        Map<String, String> errors = new LinkedHashMap<>();
        Coordinates c = pickCoordinates(f.coordinatesId, f.coordinates, errors);
        Location from = pickLocation(f.fromId, f.from, "from", errors);
        Location to = pickLocation(f.toId, f.to, "to", errors);
        if (!errors.isEmpty()) {
            throw new AppException(400, "Ошибка валидации", errors);
        }
        if (c.getId() == null) {
            coords.save(c);
            events.fire(new ChangeEvent("coordinates"));
        }
        if (from.getId() == null) {
            locations.save(from);
            events.fire(new ChangeEvent("location"));
        }
        if (to.getId() == null) {
            locations.save(to);
            events.fire(new ChangeEvent("location"));
        }
        r.setName(f.name);
        r.setCoordinates(c);
        r.setFrom(from);
        r.setTo(to);
        r.setDistance(f.distance);
        r.setRating(f.rating);
    }

    private Coordinates pickCoordinates(Long id, CoordinatesDto dto, Map<String, String> errors) {
        if (id != null) {
            Coordinates c = coords.find(id);
            if (c == null) {
                errors.put("coordinates", "Координаты с id " + id + " не найдены");
            }
            return c;
        }
        if (dto == null) {
            errors.put("coordinates", "Выберите существующие координаты или задайте новые");
            return null;
        }
        return dto.toEntity();
    }

    private Location pickLocation(Long id, LocationDto dto, String field, Map<String, String> errors) {
        if (id != null) {
            Location loc = locations.find(id);
            if (loc == null) {
                errors.put(field, "Локация с id " + id + " не найдена");
            }
            return loc;
        }
        if (dto == null) {
            errors.put(field, "Выберите существующую локацию или задайте новую");
            return null;
        }
        return dto.toEntity();
    }
}
