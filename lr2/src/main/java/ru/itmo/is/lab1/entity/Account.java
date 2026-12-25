package ru.itmo.is.lab1.entity;

public class Account {
    private String login;
    private byte[] salt;
    private byte[] passwordHash;
    private boolean admin;

    public Account() {}

    public Account(String login, byte[] salt, byte[] passwordHash) {
        this.login = login;
        this.salt = salt;
        this.passwordHash = passwordHash;
    }

    public String getLogin() { return login; }
    public byte[] getSalt() { return salt; }
    public byte[] getPasswordHash() { return passwordHash; }
    public boolean isAdmin() { return admin; }
}
