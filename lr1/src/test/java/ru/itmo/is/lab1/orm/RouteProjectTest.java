package ru.itmo.is.lab1.orm;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.eclipse.persistence.descriptors.ClassDescriptor;
import org.eclipse.persistence.mappings.OneToOneMapping;
import org.junit.jupiter.api.Test;
import ru.itmo.is.lab1.entity.Coordinates;
import ru.itmo.is.lab1.entity.Location;
import ru.itmo.is.lab1.entity.Route;

class RouteProjectTest {
    private final RouteProject project = new RouteProject();

    @Test
    void tablesAndSequences() {
        ClassDescriptor c = project.getDescriptor(Coordinates.class);
        ClassDescriptor l = project.getDescriptor(Location.class);
        ClassDescriptor r = project.getDescriptor(Route.class);
        assertEquals("coordinates", c.getTableName());
        assertEquals("location", l.getTableName());
        assertEquals("route", r.getTableName());
        assertEquals("route_id_seq", r.getSequenceNumberName());
        assertTrue(r.usesSequenceNumbers());
    }

    @Test
    void routeReferencesUseForeignKeys() {
        ClassDescriptor r = project.getDescriptor(Route.class);
        OneToOneMapping from = (OneToOneMapping) r.getMappingForAttributeName("from");
        OneToOneMapping coords = (OneToOneMapping) r.getMappingForAttributeName("coordinates");
        assertEquals(Location.class, from.getReferenceClass());
        assertEquals("from_id", from.getForeignKeyFields().get(0).getName());
        assertEquals(Coordinates.class, coords.getReferenceClass());
        assertEquals("creation_date", r.getMappingForAttributeName("creationDate").getField().getName());
    }
}
