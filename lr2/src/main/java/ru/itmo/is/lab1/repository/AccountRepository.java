package ru.itmo.is.lab1.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.persistence.expressions.ExpressionBuilder;
import ru.itmo.is.lab1.entity.Account;
import ru.itmo.is.lab1.orm.SessionProvider;

@ApplicationScoped
public class AccountRepository {
    @Inject SessionProvider sessions;

    public Account find(String login) {
        var fields = new ExpressionBuilder();
        return (Account) sessions.session().readObject(Account.class, fields.get("login").equal(login));
    }

    public void save(Account account) {
        sessions.unitOfWork().registerNewObject(account);
    }
}
