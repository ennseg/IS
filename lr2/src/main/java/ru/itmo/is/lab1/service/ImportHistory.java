package ru.itmo.is.lab1.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import ru.itmo.is.lab1.entity.Account;
import ru.itmo.is.lab1.entity.ImportOperation;
import ru.itmo.is.lab1.exception.AppException;
import ru.itmo.is.lab1.repository.AccountRepository;
import ru.itmo.is.lab1.repository.ImportOperationRepository;

@ApplicationScoped
public class ImportHistory {
    @Inject AccountRepository accounts;
    @Inject ImportOperationRepository operations;

    @Transactional(Transactional.TxType.REQUIRES_NEW)
    public long save(String login, String kind) {
        ImportOperation operation = new ImportOperation(account(login), kind);
        operations.save(operation);
        return operation.getId();
    }

    @Transactional(Transactional.TxType.MANDATORY)
    public void success(long id, int addedObjects) {
        operations.find(id).succeed(addedObjects);
    }

    @Transactional(Transactional.TxType.REQUIRES_NEW)
    public void failure(long id) {
        ImportOperation operation = operations.find(id);
        if ("RUNNING".equals(operation.getStatus())) operation.fail();
    }

    public List<Map<String,Object>> list(String login, String kind) {
        List<Map<String,Object>> result = new ArrayList<>();
        for (ImportOperation operation : operations.visibleTo(account(login), kind)) {
            Map<String,Object> row = new LinkedHashMap<>();
            row.put("id", operation.getId());
            row.put("login", operation.getOwner().getLogin());
            row.put("status", operation.getStatus());
            if (operation.getAdded() != null) row.put("added", operation.getAdded());
            result.add(row);
        }
        return result;
    }

    private Account account(String login) {
        Account account = accounts.find(login);
        if (account == null) throw new AppException(401, "Требуется вход");
        return account;
    }
}
