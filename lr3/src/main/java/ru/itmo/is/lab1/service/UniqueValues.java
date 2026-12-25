package ru.itmo.is.lab1.service;

import jakarta.inject.Inject;
import jakarta.transaction.TransactionScoped;
import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;
import ru.itmo.is.lab1.exception.AppException;
import ru.itmo.is.lab1.orm.SessionProvider;
import ru.itmo.is.lab1.repository.CoordinatesRepository;
import ru.itmo.is.lab1.repository.LocationRepository;
import ru.itmo.is.lab1.repository.RouteRepository;

@TransactionScoped
public class UniqueValues implements Serializable {
    @Inject SessionProvider sessions;
    @Inject RouteRepository routes;
    @Inject LocationRepository locations;
    @Inject CoordinatesRepository coordinates;

    private boolean locked;
    private final Set<String> routeNames = new HashSet<>();
    private final Set<String> locationNames = new HashSet<>();
    private final Set<Double> sums = new HashSet<>();

    public void route(String name, long ownId) {
        lock();
        if (!routeNames.add(name) || routes.nameTaken(name, ownId)) {
            throw new AppException(409, "Название маршрута уже занято: " + name);
        }
    }

    public void location(String name) {
        lock();
        if (!locationNames.add(name) || locations.nameTaken(name)) {
            throw new AppException(409, "Название локации уже занято: " + name);
        }
    }

    public void coordinates(double x, float y) {
        double sum = x + y;
        if (!Double.isFinite(sum)) throw new AppException(400, "Сумма координат должна быть конечной");
        lock();
        if (!sums.add(sum == 0 ? 0.0 : sum) || coordinates.sumTaken(sum)) {
            throw new AppException(409, "Координаты с такой суммой X и Y уже существуют: " + sum);
        }
    }

    public void lock() {
        if (!locked) {
            sessions.lockWrites();
            locked = true;
        }
    }
}
