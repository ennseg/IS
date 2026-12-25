package ru.itmo.is.lab1.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.List;
import org.eclipse.persistence.expressions.Expression;
import org.eclipse.persistence.expressions.ExpressionBuilder;
import org.eclipse.persistence.queries.ReadAllQuery;
import org.eclipse.persistence.queries.ReportQuery;
import org.eclipse.persistence.sessions.UnitOfWork;
import ru.itmo.is.lab1.entity.Route;
import ru.itmo.is.lab1.orm.SessionProvider;
import ru.itmo.is.lab1.interceptors.LogCacheStatistics;
import org.eclipse.persistence.queries.ReadObjectQuery;

@ApplicationScoped
public class RouteRepository {
    @Inject
    SessionProvider sp;

    @LogCacheStatistics
    public Route find(long id) {
        ReadObjectQuery query = new ReadObjectQuery(Route.class);

        query.setSelectionId(id);
        query.checkCacheByExactPrimaryKey();

        return (Route) sp.session().executeQuery(query);
    }

    public Route findForUpdate(long id) {
        ReadObjectQuery query = new ReadObjectQuery(Route.class);

        query.setSelectionId(id);
        query.dontCheckCache();
        query.refreshIdentityMapResult();

        return (Route) sp.session().executeQuery(query);
    }

    public void save(Route r) {
        UnitOfWork uow = sp.unitOfWork();
        uow.registerNewObject(r);
        uow.assignSequenceNumber(r);
    }

    public void delete(Route r) {
        sp.unitOfWork().deleteObject(r);
    }

    @LogCacheStatistics
    @SuppressWarnings("unchecked")
    public List<Route> page(String filterField, String filter, String sortField, boolean asc, int offset, int limit) {
        ReadAllQuery q = new ReadAllQuery(Route.class);
        ExpressionBuilder b = q.getExpressionBuilder();
        Expression where = filterOf(b, filterField, filter);
        if (where != null) {
            q.setSelectionCriteria(where);
        }
        Expression sort = path(b, sortField);
        q.addOrdering(asc ? sort.ascending() : sort.descending());
        q.addOrdering(b.get("id").ascending());
        q.setFirstResult(offset);
        q.setMaxRows(offset + limit);
        return (List<Route>) sp.session().executeQuery(q);
    }

    public long count(String filterField, String filter) {
        ExpressionBuilder b = new ExpressionBuilder();
        return count(b, filterOf(b, filterField, filter));
    }

    @SuppressWarnings("unchecked")
    public List<Route> findByRating(int rating) {
        ReadAllQuery q = new ReadAllQuery(Route.class);
        q.setSelectionCriteria(q.getExpressionBuilder().get("rating").equal(rating));
        q.addAscendingOrdering("id");
        return (List<Route>) sp.session().executeQuery(q);
    }

    @SuppressWarnings("unchecked")
    public Route findOneByRating(int rating) {
        ReadAllQuery q = new ReadAllQuery(Route.class);
        q.setSelectionCriteria(q.getExpressionBuilder().get("rating").equal(rating));
        q.addAscendingOrdering("id");
        q.setMaxRows(1);
        List<Route> list = (List<Route>) sp.session().executeQuery(q);
        return list.isEmpty() ? null : list.get(0);
    }

    @SuppressWarnings("unchecked")
    public List<Integer> ratings() {
        ReportQuery q = new ReportQuery(Route.class, new ExpressionBuilder());
        q.addAttribute("rating");
        q.setShouldReturnSingleAttribute(true);
        return (List<Integer>) sp.session().executeQuery(q);
    }

    @SuppressWarnings("unchecked")
    public List<Route> findBetween(long fromId, long toId) {
        ReadAllQuery q = new ReadAllQuery(Route.class);
        ExpressionBuilder b = q.getExpressionBuilder();
        q.setSelectionCriteria(b.get("from").get("id").equal(fromId).and(b.get("to").get("id").equal(toId)));
        return (List<Route>) sp.session().executeQuery(q);
    }

    public long countByCoordinates(long id) {
        ExpressionBuilder b = new ExpressionBuilder();
        return count(b, b.get("coordinates").get("id").equal(id));
    }

    public long countByLocation(long id) {
        ExpressionBuilder b = new ExpressionBuilder();
        return count(b, b.get("from").get("id").equal(id).or(b.get("to").get("id").equal(id)));
    }

    private long count(ExpressionBuilder b, Expression where) {
        ReportQuery q = new ReportQuery(Route.class, b);
        q.addCount();
        q.setShouldReturnSingleValue(true);
        if (where != null) {
            q.setSelectionCriteria(where);
        }
        return ((Number) sp.session().executeQuery(q)).longValue();
    }

    private Expression filterOf(ExpressionBuilder b, String field, String filter) {
        if (filter == null || filter.isBlank()) {
            return null;
        }
        String s = filter.toLowerCase().replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
        return path(b, field).toLowerCase().like("%" + s + "%", "\\");
    }

    private Expression path(ExpressionBuilder b, String field) {
        Expression e = b;
        for (String s : field.split("\\.")) {
            e = e.get(s);
        }
        return e;
    }
    public boolean nameTaken(String name, long ownId) {
        ExpressionBuilder fields = new ExpressionBuilder();
        return sp.session().readObject(Route.class,
                fields.get("name").equal(name).and(fields.get("id").notEqual(ownId))) != null;
    }
}
