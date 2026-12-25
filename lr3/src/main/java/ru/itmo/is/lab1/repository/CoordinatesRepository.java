package ru.itmo.is.lab1.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.List;
import org.eclipse.persistence.expressions.ExpressionBuilder;
import org.eclipse.persistence.queries.ReadAllQuery;
import org.eclipse.persistence.sessions.UnitOfWork;
import ru.itmo.is.lab1.entity.Coordinates;
import ru.itmo.is.lab1.orm.SessionProvider;
import ru.itmo.is.lab1.interceptors.LogCacheStatistics;
import org.eclipse.persistence.queries.ReadObjectQuery;

@ApplicationScoped
public class CoordinatesRepository {
    @Inject
    SessionProvider sp;

    @LogCacheStatistics
    @SuppressWarnings("unchecked")
    public List<Coordinates> findAll() {
        ReadAllQuery q = new ReadAllQuery(Coordinates.class);
        q.addAscendingOrdering("id");
        return (List<Coordinates>) sp.session().executeQuery(q);
    }

    @LogCacheStatistics
    public Coordinates find(long id) {
        ReadObjectQuery query = new ReadObjectQuery(Coordinates.class);

        query.setSelectionId(id);
        query.checkCacheByExactPrimaryKey();

        return (Coordinates) sp.session().executeQuery(query);
    }

    public void save(Coordinates c) {
        UnitOfWork uow = sp.unitOfWork();
        uow.registerNewObject(c);
        uow.assignSequenceNumber(c);
    }

    public void delete(Coordinates c) {
        sp.unitOfWork().deleteObject(c);
    }
    public boolean sumTaken(double sum) {
        ExpressionBuilder fields = new ExpressionBuilder();
        return sp.session().readObject(Coordinates.class,
                org.eclipse.persistence.expressions.ExpressionMath.add(fields.get("x"), fields.get("y")).equal(sum)) != null;
    }
}
