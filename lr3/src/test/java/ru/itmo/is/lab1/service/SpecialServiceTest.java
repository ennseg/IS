package ru.itmo.is.lab1.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import jakarta.enterprise.event.Event;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.itmo.is.lab1.dto.LocationDto;
import ru.itmo.is.lab1.dto.RouteDto;
import ru.itmo.is.lab1.dto.RouteForm;
import ru.itmo.is.lab1.entity.Route;
import ru.itmo.is.lab1.exception.AppException;
import ru.itmo.is.lab1.repository.LocationRepository;
import ru.itmo.is.lab1.repository.RouteRepository;

class SpecialServiceTest {
    private SpecialService service;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        service = new SpecialService();
        service.unique = mock(UniqueValues.class);
        service.sessions = mock(ru.itmo.is.lab1.orm.SessionProvider.class);
        service.routes = mock(RouteRepository.class);
        service.locations = mock(LocationRepository.class);
        service.routeService = mock(RouteService.class);
        service.events = mock(Event.class);
    }

    @Test
    void deleteAllByRatingDeletesEveryRoute() {
        Route a = TestData.route(1, "A", 5, 3);
        Route b = TestData.route(2, "B", 5, 3);
        when(service.routes.findByRating(3)).thenReturn(List.of(a, b));

        assertEquals(2, service.deleteAllByRating(3));

        verify(service.routes).delete(a);
        verify(service.routes).delete(b);
        verify(service.events).fire(new ChangeEvent("route"));
    }

    @Test
    void deleteAllByRatingRejectsNonPositive() {
        AppException e = assertThrows(AppException.class, () -> service.deleteAllByRating(0));
        assertEquals(400, e.getStatus());
    }

    @Test
    void deleteOneByRatingDeletesOnlyOne() {
        Route a = TestData.route(1, "A", 5, 3);
        when(service.routes.findOneByRating(3)).thenReturn(a);

        RouteDto d = service.deleteOneByRating(3);

        assertEquals(1, d.id);
        verify(service.routes).delete(a);
    }

    @Test
    void deleteOneByRatingWithoutRoutesGives404() {
        AppException e = assertThrows(AppException.class, () -> service.deleteOneByRating(3));
        assertEquals(404, e.getStatus());
        verify(service.routes, never()).delete(any());
    }

    @Test
    void uniqueRatingsAreDistinctAndSorted() {
        when(service.routes.ratings()).thenReturn(List.of(5, 1, 5, 3, 1));
        assertEquals(List.of(1, 3, 5), service.uniqueRatings());
    }

    @Test
    void betweenSortsByChosenField() {
        when(service.locations.find(1)).thenReturn(TestData.location(1, "A"));
        when(service.locations.find(2)).thenReturn(TestData.location(2, "B"));
        when(service.routes.findBetween(1, 2)).thenReturn(List.of(
                TestData.route(1, "x", 30, 1),
                TestData.route(2, "y", 10, 1),
                TestData.route(3, "z", 20, 1)));

        List<RouteDto> asc = service.between(1, 2, "distance", "asc");
        List<RouteDto> desc = service.between(1, 2, "distance", "desc");

        assertEquals(List.of(2L, 3L, 1L), asc.stream().map(r -> r.id).toList());
        assertEquals(List.of(1L, 3L, 2L), desc.stream().map(r -> r.id).toList());
    }

    @Test
    void betweenRejectsUnknownSort() {
        AppException e = assertThrows(AppException.class, () -> service.between(1, 2, "secret", "asc"));
        assertEquals(400, e.getStatus());
    }

    @Test
    void addBetweenRequiresExistingLocations() {
        RouteForm f = new RouteForm();
        f.fromId = 1L;

        AppException e = assertThrows(AppException.class, () -> service.addBetween(f));

        assertEquals(400, e.getStatus());
        assertEquals("Выберите конечную локацию", e.getErrors().get("to"));
        verify(service.routeService, never()).create(any());
    }

    @Test
    void addBetweenIgnoresNewLocations() {
        RouteForm f = new RouteForm();
        f.fromId = 1L;
        f.toId = 2L;
        f.from = new LocationDto();

        service.addBetween(f);

        assertNull(f.from);
        verify(service.routeService).create(f);
    }
}
