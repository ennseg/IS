package ru.itmo.is.lab1.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import jakarta.enterprise.event.Event;
import org.junit.jupiter.api.Test;
import ru.itmo.is.lab1.entity.Coordinates;
import ru.itmo.is.lab1.entity.Location;
import ru.itmo.is.lab1.exception.AppException;
import ru.itmo.is.lab1.repository.CoordinatesRepository;
import ru.itmo.is.lab1.repository.LocationRepository;
import ru.itmo.is.lab1.repository.RouteRepository;

class LinkedDeleteTest {
    @SuppressWarnings("unchecked")
    private LocationService locationService() {
        LocationService s = new LocationService();
        s.unique = mock(UniqueValues.class);
        s.locations = mock(LocationRepository.class);
        s.routes = mock(RouteRepository.class);
        s.events = mock(Event.class);
        return s;
    }

    @SuppressWarnings("unchecked")
    private CoordinatesService coordinatesService() {
        CoordinatesService s = new CoordinatesService();
        s.unique = mock(UniqueValues.class);
        s.coords = mock(CoordinatesRepository.class);
        s.routes = mock(RouteRepository.class);
        s.events = mock(Event.class);
        return s;
    }

    @Test
    void usedLocationIsNotDeleted() {
        LocationService s = locationService();
        when(s.locations.find(1)).thenReturn(TestData.location(1, "A"));
        when(s.routes.countByLocation(1)).thenReturn(3L);

        AppException e = assertThrows(AppException.class, () -> s.delete(1));

        assertEquals(409, e.getStatus());
        verify(s.locations, never()).delete(any(Location.class));
    }

    @Test
    void freeLocationIsDeleted() {
        LocationService s = locationService();
        Location loc = TestData.location(1, "A");
        when(s.locations.find(1)).thenReturn(loc);

        s.delete(1);

        verify(s.locations).delete(loc);
        verify(s.events).fire(new ChangeEvent("location"));
    }

    @Test
    void usedCoordinatesAreNotDeleted() {
        CoordinatesService s = coordinatesService();
        when(s.coords.find(5)).thenReturn(TestData.coordinates(5));
        when(s.routes.countByCoordinates(5)).thenReturn(1L);

        AppException e = assertThrows(AppException.class, () -> s.delete(5));

        assertEquals(409, e.getStatus());
        verify(s.coords, never()).delete(any(Coordinates.class));
    }

    @Test
    void missingCoordinatesGive404() {
        CoordinatesService s = coordinatesService();
        AppException e = assertThrows(AppException.class, () -> s.delete(5));
        assertEquals(404, e.getStatus());
    }
}
