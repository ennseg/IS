package ru.itmo.is.lab1.auth;

import java.util.Base64;

final class Secrets {
    static byte[] read(String name) {
        String value = System.getenv(name);
        if (value == null) throw new IllegalStateException("Задайте " + name + " в окружении WildFly");
        byte[] bytes = Base64.getDecoder().decode(value);
        if (bytes.length < 32) throw new IllegalStateException(name + ": требуется минимум 32 байта");
        return bytes;
    }
    private Secrets() {}
}
