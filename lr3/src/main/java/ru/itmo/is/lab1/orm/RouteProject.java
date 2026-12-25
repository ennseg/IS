package ru.itmo.is.lab1.orm;

import org.eclipse.persistence.descriptors.RelationalDescriptor;
import org.eclipse.persistence.mappings.OneToOneMapping;
import org.eclipse.persistence.sessions.Project;
import ru.itmo.is.lab1.entity.Coordinates;
import ru.itmo.is.lab1.entity.Location;
import ru.itmo.is.lab1.entity.Route;
import ru.itmo.is.lab1.entity.Account;
import ru.itmo.is.lab1.entity.ImportOperation;

public class RouteProject extends Project {
    public RouteProject() { 
        setName("routes");
        addDescriptor(coordinates());
        addDescriptor(location());
        addDescriptor(route());
        addDescriptor(account());
        addDescriptor(importOperation());
    }

    private RelationalDescriptor account() {
        RelationalDescriptor d = new RelationalDescriptor();
        d.setJavaClass(Account.class);
        d.setTableName("route_account");
        d.setPrimaryKeyFieldName("route_account.login");
        d.addDirectMapping("login", "route_account.login");
        d.addDirectMapping("salt", "salt");
        d.addDirectMapping("passwordHash", "password_hash");
        d.addDirectMapping("admin", "is_admin");
        d.alwaysRefreshCache();
        d.disableCacheHits();
        return d;
    }

    private RelationalDescriptor importOperation() {
        RelationalDescriptor d = descriptor(ImportOperation.class, "route_import");
        d.addMapping(reference("owner", Account.class, "route_import.login", "route_account.login"));
        d.addDirectMapping("kind", "kind");
        d.addDirectMapping("status", "status");
        d.addDirectMapping("added", "added");
        return d;
    }

    private RelationalDescriptor coordinates() {
        RelationalDescriptor d = descriptor(Coordinates.class, "coordinates");
        d.addDirectMapping("x", "x");
        d.addDirectMapping("y", "y");
        enableCache(d);
        return d;
    }

    private RelationalDescriptor location() {
        RelationalDescriptor d = descriptor(Location.class, "location");
        d.addDirectMapping("x", "x");
        d.addDirectMapping("y", "y");
        d.addDirectMapping("name", "name");
        enableCache(d);
        return d;
    }

    private RelationalDescriptor route() {
        RelationalDescriptor d = descriptor(Route.class, "route");
        d.addDirectMapping("version", "version");
        d.addDirectMapping("name", "name");
        d.addDirectMapping("creationDate", "creation_date");
        d.addDirectMapping("distance", "distance");
        d.addDirectMapping("rating", "rating");
        d.addMapping(reference("coordinates", Coordinates.class, "route.coordinates_id", "coordinates.id"));
        d.addMapping(reference("from", Location.class, "route.from_id", "location.id"));
        d.addMapping(reference("to", Location.class, "route.to_id", "location.id"));
        enableCache(d);
        return d;
    }

    private RelationalDescriptor descriptor(Class<?> cls, String table) {
        RelationalDescriptor d = new RelationalDescriptor();
        d.setJavaClass(cls);
        d.setTableName(table);
        d.setPrimaryKeyFieldName(table + ".id");
        d.setSequenceNumberFieldName(table + ".id");
        d.setSequenceNumberName(table + "_id_seq");
        d.addDirectMapping("id", table + ".id");
        d.alwaysRefreshCache();
        d.disableCacheHits();
        return d;
    }

    private OneToOneMapping reference(String attr, Class<?> cls, String fk, String pk) {
        OneToOneMapping m = new OneToOneMapping();
        m.setAttributeName(attr);
        m.setReferenceClass(cls);
        m.addForeignKeyFieldName(fk, pk);
        m.dontUseIndirection();
        return m;
    }

    private void enableCache(RelationalDescriptor descriptor) {
        descriptor.dontAlwaysRefreshCache();
        descriptor.dontDisableCacheHits();

        descriptor.setIdentityMapClass(EhcacheIdentityMap.class);
    }
}
