package ru.itmo.is.lab1.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import jakarta.enterprise.event.Event;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import ru.itmo.is.lab1.dto.CoordinatesDto;
import ru.itmo.is.lab1.dto.PageDto;
import ru.itmo.is.lab1.dto.RouteForm;
import ru.itmo.is.lab1.entity.Coordinates;
import ru.itmo.is.lab1.entity.Location;
import ru.itmo.is.lab1.entity.Route;
import ru.itmo.is.lab1.exception.AppException;
import ru.itmo.is.lab1.repository.CoordinatesRepository;
import ru.itmo.is.lab1.repository.LocationRepository;
import ru.itmo.is.lab1.repository.RouteRepository;

class RouteServiceTest {
    private RouteService service;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        service = new RouteService();
        service.unique = mock(UniqueValues.class);
        service.sessions = mock(ru.itmo.is.lab1.orm.SessionProvider.class);
        service.routes = mock(RouteRepository.class);
        service.coords = mock(CoordinatesRepository.class);
        service.locations = mock(LocationRepository.class);
        service.events = mock(Event.class);
    }

    private RouteForm form() {
        RouteForm f = new RouteForm();
        f.name = "Route";
        f.fromId = 1L;
        f.toId = 2L;
        f.distance = 10;
        f.rating = 5;
        return f;
    }

    @Test
    void createWithNewCoordinatesAndExistingLocations() {
        Location a = TestData.location(1, "A");
        Location b = TestData.location(2, "B");
        when(service.locations.find(1)).thenReturn(a);
        when(service.locations.find(2)).thenReturn(b);
        RouteForm f = form();
        f.coordinates = new CoordinatesDto();
        f.coordinates.x = 3.0;
        f.coordinates.y = 4f;

        service.create(f);

        ArgumentCaptor<Route> saved = ArgumentCaptor.forClass(Route.class);
        verify(service.routes).save(saved.capture());
        Route r = saved.getValue();
        assertEquals("Route", r.getName());
        assertNotNull(r.getCreationDate());
        assertEquals(3.0, r.getCoordinates().getX());
        assertSame(a, r.getFrom());
        assertSame(b, r.getTo());
        verify(service.coords).save(any(Coordinates.class));
        verify(service.locations, never()).save(any());
        verify(service.events).fire(new ChangeEvent("coordinates"));
        verify(service.events).fire(new ChangeEvent("route"));
    }

    @Test
    void createWithoutCoordinatesAndMissingLocationFails() {
        when(service.locations.find(1)).thenReturn(TestData.location(1, "A"));
        RouteForm f = form();

        AppException e = assertThrows(AppException.class, () -> service.create(f));

        assertEquals(400, e.getStatus());
        assertTrue(e.getErrors().containsKey("coordinates"));
        assertTrue(e.getErrors().containsKey("to"));
        verify(service.routes, never()).save(any());
    }

    @Test
    void updateChangesExistingRoute() {
        Route r = TestData.route(7, "Old", 5, 1);
        when(service.routes.findForUpdate(7)).thenReturn(r);
        when(service.coords.find(1)).thenReturn(TestData.coordinates(1));
        when(service.locations.find(1)).thenReturn(TestData.location(1, "A"));
        when(service.locations.find(2)).thenReturn(TestData.location(2, "B"));
        RouteForm f = form();
        f.coordinatesId = 1L;
        f.name = "New";
        f.version = 0L;

        service.update(7, f);

        assertEquals("New", r.getName());
        assertEquals(10, r.getDistance());
        assertEquals(5, r.getRating());
    }

    @Test
    void staleUpdateCannotOverwriteCurrentRoute() {
        Route r = TestData.route(7, "Current", 10, 5);
        r.setVersion(2);
        when(service.routes.findForUpdate(7)).thenReturn(r);
        RouteForm f = form();
        f.version = 1L;
        assertEquals(409, assertThrows(AppException.class, () -> service.update(7, f)).getStatus());
        assertEquals("Current", r.getName());
        assertEquals(2, r.getVersion());
        verify(service.events, never()).fire(any());
    }

    @Test
    void updateRequiresClientVersion() {
        when(service.routes.findForUpdate(7)).thenReturn(TestData.route(7, "Current", 10, 5));
        assertEquals(428, assertThrows(AppException.class, () -> service.update(7, form())).getStatus());
    }

    @Test
    void getMissingRouteGives404() {
        AppException e = assertThrows(AppException.class, () -> service.get(42));
        assertEquals(404, e.getStatus());
    }

    @Test
    void pageRejectsUnknownSortField() {
        AppException e = assertThrows(AppException.class, () -> service.page(0, 10, "secret", "asc", "name", null));
        assertEquals(400, e.getStatus());
    }

    @Test
    void pagePassesOffsetAndTotal() {
        when(service.routes.page("from.name", "mos", "name", false, 20, 10))
                .thenReturn(List.of(TestData.route(1, "R", 5, 1)));
        when(service.routes.count("from.name", "mos")).thenReturn(21L);

        PageDto p = service.page(2, 10, "name", "desc", "from.name", "mos");

        assertEquals(1, p.items.size());
        assertEquals(21, p.total);
    }
}
