package ru.itmo.is.lab1.orm;

import jakarta.annotation.PreDestroy;
import jakarta.annotation.Priority;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.Initialized;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import jakarta.validation.Validator;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import org.eclipse.persistence.descriptors.ClassDescriptor;
import org.eclipse.persistence.platform.database.PostgreSQLPlatform;
import org.eclipse.persistence.platform.server.wildfly.WildFlyPlatform;
import org.eclipse.persistence.sequencing.NativeSequence;
import org.eclipse.persistence.sessions.DatabaseLogin;
import org.eclipse.persistence.sessions.JNDIConnector;
import org.eclipse.persistence.sessions.Session;
import org.eclipse.persistence.sessions.UnitOfWork;
import org.eclipse.persistence.sessions.server.ServerSession;
import jakarta.annotation.Resource;
import jakarta.transaction.TransactionManager;
import jakarta.transaction.TransactionSynchronizationRegistry;
import org.apache.commons.dbcp2.managed.BasicManagedDataSource;
import java.sql.SQLException;

@ApplicationScoped
public class SessionProvider {
    @Resource(lookup = "java:jboss/TransactionManager")
    private TransactionManager transactionManager;

    @Resource(lookup = "java:comp/TransactionSynchronizationRegistry")
    private TransactionSynchronizationRegistry transactionRegistry;

    private BasicManagedDataSource basicDataSource;

    @Inject
    Validator validator;

    private ServerSession server;

    void start(@Observes @Priority(100) @Initialized(ApplicationScoped.class) Object e) throws IOException {
        CacheConfiguration.createCacheManager();

        basicDataSource =  new BasicManagedDataSource();
        ConnectionPool.configure(basicDataSource);

        basicDataSource.setTransactionManager(transactionManager);
        basicDataSource.setTransactionSynchronizationRegistry(transactionRegistry);

        JNDIConnector connector = new JNDIConnector(basicDataSource);

        DatabaseLogin login = new DatabaseLogin();
        login.setPlatform(new PostgreSQLPlatform());
        login.setConnector(connector);
        login.setUsesExternalConnectionPooling(true);
        login.setUsesExternalTransactionController(true);

        for (String table : new String[] {"coordinates", "location", "route", "route_import"}) {
            login.addSequence(new NativeSequence(table + "_id_seq", 1, false));
        }

        RouteProject project = new RouteProject();
        project.setLogin(login);

        ValidationListener listener = new ValidationListener(validator);

        for (ClassDescriptor d : project.getOrderedDescriptors()) {
            d.getEventManager().addListener(listener);
        }

        server = (ServerSession) project.createServerSession();
        server.setServerPlatform(new WildFlyPlatform(server));
        server.login();

        createSchema();
    }

    @PreDestroy
    void stop() {
        if (server != null && server.isConnected()) {
            server.logout();
        }

        if (basicDataSource != null) {
            try {
                basicDataSource.close();
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }

        CacheConfiguration.close();
    }

    public Session session() {
        UnitOfWork uow = server.getActiveUnitOfWork();
        return uow != null ? uow : server;
    }

    public UnitOfWork unitOfWork() {
        return server.getActiveUnitOfWork();
    }

    public void lockWrites() {
        UnitOfWork unit = unitOfWork();
        unit.beginEarlyTransaction();
        // Must be the first SQL statement of every domain write transaction.
        unit.executeNonSelectingSQL("SET TRANSACTION ISOLATION LEVEL READ COMMITTED");
        unit.executeSelectingCall(new org.eclipse.persistence.queries.SQLCall(
                "SELECT 1 FROM pg_advisory_xact_lock(1897401, hashtext(current_schema()))"));
    }

    public void beginSnapshot() {
        UnitOfWork unit = unitOfWork();
        unit.beginEarlyTransaction();
        unit.executeNonSelectingSQL("SET TRANSACTION ISOLATION LEVEL REPEATABLE READ, READ ONLY");
    }

    private void createSchema() throws IOException {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(
                getClass().getResourceAsStream("/schema.sql"), StandardCharsets.UTF_8))) {
            String line;
            while ((line = in.readLine()) != null) {
                if (!line.isBlank()) {
                    server.executeNonSelectingSQL(line);
                }
            }
        }
    }
}
