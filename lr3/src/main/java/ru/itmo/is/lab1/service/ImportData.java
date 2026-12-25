package ru.itmo.is.lab1.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.io.InputStream;
import ru.itmo.is.lab1.fileparser.ImportParser;
import ru.itmo.is.lab1.dto.LocationDto;
import ru.itmo.is.lab1.dto.CoordinatesDto;
import ru.itmo.is.lab1.dto.RouteForm;
import ru.itmo.is.lab1.dto.filedto.*;
import ru.itmo.is.lab1.exception.AppException;

@ApplicationScoped
public class ImportData {
    @Inject ImportParser parser;
    @Inject RouteService routes;
    @Inject CoordinatesService coordinates;
    @Inject LocationService locations;
    @Inject ImportHistory history;

    @Transactional
    public int importRoutes(long operationId, InputStream input) {
        RouteFile file = parser.read(input, RouteFile.class);
        int addedObjects = 0;
        for (RouteForm row : file.routes) {
            try {
                validateRoute(row);
                routes.create(row);
                addedObjects++;
            } catch (AppException e) {
                throw rowError(addedObjects + 1, e);
            }
        }
        history.success(operationId, addedObjects);
        return addedObjects;
    }

    @Transactional
    public int importLocations(long operationId, InputStream input) {
        LocationFile file = parser.read(input, LocationFile.class);
        int addedObjects = 0;
        for (LocationDto row : file.locations) {
            try {
                locations.create(row);
                addedObjects++;
            } catch (AppException e) {
                throw rowError(addedObjects + 1, e);
            }
        }
        history.success(operationId, addedObjects);
        return addedObjects;
    }

    @Transactional
    public int importCoordinates(long operationId, InputStream input) {
        CoordinatesFile file = parser.read(input, CoordinatesFile.class);
        int addedObjects = 0;
        for (CoordinatesDto row : file.coordinates) {
            try {
                coordinates.create(row);
                addedObjects++;
            } catch (AppException e) {
                throw rowError(addedObjects + 1, e);
            }
        }
        history.success(operationId, addedObjects);
        return addedObjects;
    }

    private void validateRoute(RouteForm row) {
        if (row.coordinates == null || row.from == null || row.to == null ||
                row.coordinatesId != null || row.fromId != null || row.toId != null ||
                row.coordinates.id != null || row.from.id != null || row.to.id != null) {
            throw new AppException(400, "Задайте coordinates, from и to внутри маршрута без идентификаторов");
        }
    }

    private AppException rowError(int rowNumber, AppException cause) {
        return new AppException(cause.getStatus(), "Запись " + rowNumber + ": " + cause.getMessage(), cause.getErrors());
    }
}
