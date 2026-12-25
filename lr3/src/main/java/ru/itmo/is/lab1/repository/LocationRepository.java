package ru.itmo.is.lab1.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.List;
import org.eclipse.persistence.expressions.ExpressionBuilder;
import org.eclipse.persistence.queries.ReadAllQuery;
import org.eclipse.persistence.queries.ReadObjectQuery;
import org.eclipse.persistence.sessions.UnitOfWork;
import ru.itmo.is.lab1.entity.Location;
import ru.itmo.is.lab1.orm.SessionProvider;
import ru.itmo.is.lab1.interceptors.LogCacheStatistics;

@ApplicationScoped
public class LocationRepository {
    @Inject
    SessionProvider sp;

    @LogCacheStatistics
    @SuppressWarnings("unchecked")
    public List<Location> findAll() {
        ReadAllQuery q = new ReadAllQuery(Location.class);
        q.addAscendingOrdering("id");
        return (List<Location>) sp.session().executeQuery(q);
    }

    @LogCacheStatistics
    public Location find(long id) {
        ReadObjectQuery query = new ReadObjectQuery(Location.class);

        query.setSelectionId(id);
        query.checkCacheByExactPrimaryKey();

        return (Location) sp.session().executeQuery(query);
    }

    public void save(Location loc) {
        UnitOfWork uow = sp.unitOfWork();
        uow.registerNewObject(loc);
        uow.assignSequenceNumber(loc);
    }

    public void delete(Location loc) {
        sp.unitOfWork().deleteObject(loc);
    }
    public boolean nameTaken(String name) {
        ExpressionBuilder fields = new ExpressionBuilder();
        return sp.session().readObject(Location.class,
                fields.get("name").equal(name)) != null;
    }
}
