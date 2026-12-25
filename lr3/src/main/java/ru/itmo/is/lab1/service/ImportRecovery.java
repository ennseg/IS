package ru.itmo.is.lab1.service;

import jakarta.annotation.Priority;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.Initialized;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import java.util.logging.Level;
import java.util.logging.Logger;

@ApplicationScoped
public class ImportRecovery {

    private static final Logger logger =
            Logger.getLogger(ImportRecovery.class.getName());

    @Inject
    ImportCoordinator coordinator;

    // SessionProvider initializes the database first, at priority 100.
    public void start(@Observes @Priority(200) @Initialized(ApplicationScoped.class) Object event) {
        try {
            logger.info("Начало проверки незавершённых импортов");
            coordinator.recover();
            logger.info("Проверка незавершённых импортов завершена");
        } catch (RuntimeException e) {
            logger.log(Level.SEVERE, "Ошибка восстановления операций импорта", e);
        }
    }
}
