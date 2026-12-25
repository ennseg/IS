package ru.itmo.is.lab1.auth;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.security.MessageDigest;
import ru.itmo.is.lab1.entity.Account;
import ru.itmo.is.lab1.exception.AppException;
import ru.itmo.is.lab1.repository.AccountRepository;
import ru.itmo.is.lab1.orm.SessionProvider;

@ApplicationScoped
public class AccountService {
    @Inject AccountRepository accounts;
    @Inject SessionProvider sessions;

    @Transactional
    public void register(String login, String password) {
        byte[] salt = Passwords.salt();
        byte[] hash = Passwords.hash(password, salt);
        sessions.lockWrites();
        if (accounts.find(login) != null) throw new AppException(409, "Логин уже используется");
        accounts.save(new Account(login, salt, hash));
    }

    public void authenticate(String login, String password) {
        Account account = accounts.find(login);
        byte[] hash = Passwords.hash(password, account == null ? new byte[16] : account.getSalt());
        if (account == null || !MessageDigest.isEqual(hash, account.getPasswordHash())) {
            throw new AppException(401, "Неверный логин или пароль");
        }
    }
}
