package ru.itmo.is.lab1.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.List;
import org.eclipse.persistence.expressions.ExpressionBuilder;
import org.eclipse.persistence.queries.ReadAllQuery;
import ru.itmo.is.lab1.entity.Account;
import ru.itmo.is.lab1.entity.ImportOperation;
import ru.itmo.is.lab1.orm.SessionProvider;
import org.eclipse.persistence.queries.ReadObjectQuery;

@ApplicationScoped
public class ImportOperationRepository {
    @Inject SessionProvider sessions;

    public void save(ImportOperation operation) {
        var unit = sessions.unitOfWork();
        unit.registerNewObject(operation);
        unit.assignSequenceNumber(operation);
    }

    public ImportOperation find(long id) {
        var fields = new ExpressionBuilder();
        return (ImportOperation) sessions.session().readObject(ImportOperation.class, fields.get("id").equal(id));
    }

    public ImportOperation findForUpdate(long id) {
        ReadObjectQuery query = new ReadObjectQuery(ImportOperation.class);

        query.setSelectionId(id);
        query.dontCheckCache();
        query.refreshIdentityMapResult();
        query.acquireLocks();

        return (ImportOperation) sessions.unitOfWork()
                .executeQuery(query);
    }

    @SuppressWarnings("unchecked")
    public List<ImportOperation> findUnfinished() {

        ExpressionBuilder fields = new ExpressionBuilder();

        var criteria = fields.get("status").equal("RUNNING")
                .or(fields.get("status").equal("FAILED"));

        ReadAllQuery query = new ReadAllQuery(ImportOperation.class, criteria);

        return (List<ImportOperation>) sessions.session().executeQuery(query);
    }

    @SuppressWarnings("unchecked")
    public List<ImportOperation> visibleTo(Account viewer, String kind) {
        var fields = new ExpressionBuilder();
        var criteria = fields.get("kind").equal(kind);
        if (!viewer.isAdmin()) {
            criteria = criteria.and(fields.get("owner").get("login").equal(viewer.getLogin()));
        }
        var query = new ReadAllQuery(ImportOperation.class, criteria);
        query.addDescendingOrdering("id");
        return (List<ImportOperation>) sessions.session().executeQuery(query);
    }
}
