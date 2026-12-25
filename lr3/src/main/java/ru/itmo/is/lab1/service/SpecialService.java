package ru.itmo.is.lab1.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import ru.itmo.is.lab1.dto.RouteDto;
import ru.itmo.is.lab1.dto.RouteForm;
import ru.itmo.is.lab1.entity.Route;
import ru.itmo.is.lab1.exception.AppException;
import ru.itmo.is.lab1.repository.LocationRepository;
import ru.itmo.is.lab1.repository.RouteRepository;

@ApplicationScoped
public class SpecialService {
    @Inject UniqueValues unique;
    @Inject ru.itmo.is.lab1.orm.SessionProvider sessions;
    static final Map<String, Comparator<Route>> SORTS = Map.of(
            "id", Comparator.comparingLong(Route::getId),
            "name", Comparator.comparing(Route::getName),
            "creationDate", Comparator.comparing(Route::getCreationDate),
            "distance", Comparator.comparingInt(Route::getDistance),
            "rating", Comparator.comparing(Route::getRating));

    @Inject
    RouteRepository routes;

    @Inject
    LocationRepository locations;

    @Inject
    RouteService routeService;

    @Inject
    Event<ChangeEvent> events;

    @Transactional
    public int deleteAllByRating(int rating) {
        unique.lock();
        checkRating(rating);
        List<Route> list = routes.findByRating(rating);
        for (Route r : list) {
            routes.delete(r);
        }
        if (!list.isEmpty()) {
            events.fire(new ChangeEvent("route"));
        }
        return list.size();
    }

    @Transactional
    public RouteDto deleteOneByRating(int rating) {
        unique.lock();
        checkRating(rating);
        Route r = routes.findOneByRating(rating);
        if (r == null) {
            throw new AppException(404, "Маршрутов с рейтингом " + rating + " нет");
        }
        routes.delete(r);
        events.fire(new ChangeEvent("route"));
        return RouteDto.from(r);
    }

    public List<Integer> uniqueRatings() {
        return new ArrayList<>(new TreeSet<>(routes.ratings()));
    }

    @Transactional
    public List<RouteDto> between(long fromId, long toId, String sort, String dir) {
        Comparator<Route> cmp = SORTS.get(sort);
        if (cmp == null) {
            throw new AppException(400, "Нельзя сортировать по полю " + sort);
        }
        sessions.beginSnapshot();
        if (locations.find(fromId) == null || locations.find(toId) == null) {
            throw new AppException(404, "Локация не найдена");
        }
        if ("desc".equals(dir)) {
            cmp = cmp.reversed();
        }
        return routes.findBetween(fromId, toId).stream().sorted(cmp).map(RouteDto::from).toList();
    }

    @Transactional
    public RouteDto addBetween(RouteForm f) {
        Map<String, String> errors = new LinkedHashMap<>();
        if (f.fromId == null) {
            errors.put("from", "Выберите начальную локацию");
        }
        if (f.toId == null) {
            errors.put("to", "Выберите конечную локацию");
        }
        if (!errors.isEmpty()) {
            throw new AppException(400, "Ошибка валидации", errors);
        }
        f.from = null;
        f.to = null;
        return routeService.create(f);
    }

    private void checkRating(int rating) {
        if (rating < 1) {
            throw new AppException(400, "Рейтинг должен быть больше 0");
        }
    }
}
