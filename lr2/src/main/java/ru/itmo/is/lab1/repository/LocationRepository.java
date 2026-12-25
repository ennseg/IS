package ru.itmo.is.lab1.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.List;
import org.eclipse.persistence.expressions.ExpressionBuilder;
import org.eclipse.persistence.queries.ReadAllQuery;
import org.eclipse.persistence.sessions.UnitOfWork;
import ru.itmo.is.lab1.entity.Location;
import ru.itmo.is.lab1.orm.SessionProvider;

@ApplicationScoped
public class LocationRepository {
    @Inject
    SessionProvider sp;

    @SuppressWarnings("unchecked")
    public List<Location> findAll() {
        ReadAllQuery q = new ReadAllQuery(Location.class);
        q.addAscendingOrdering("id");
        return (List<Location>) sp.session().executeQuery(q);
    }

    public Location find(long id) {
        ExpressionBuilder b = new ExpressionBuilder();
        return (Location) sp.session().readObject(Location.class, b.get("id").equal(id));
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
