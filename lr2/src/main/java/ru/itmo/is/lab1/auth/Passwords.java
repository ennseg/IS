package ru.itmo.is.lab1.auth;

import java.security.*;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import javax.crypto.*;
import javax.crypto.spec.*;

final class Passwords {
    private static final SecureRandom RANDOM = new SecureRandom();
    static byte[] salt() {
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        return salt;
    }
    static byte[] hash(String password, byte[] salt) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(Secrets.read("ROUTE_PASSWORD_PEPPER"), "HmacSHA256"));
            byte[] digest = mac.doFinal(password.getBytes(StandardCharsets.UTF_8));
            var spec = new PBEKeySpec(Base64.getEncoder().encodeToString(digest).toCharArray(), salt, 600000, 256);
            try {
                return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
            } finally {
                spec.clearPassword();
            }
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }
    private Passwords() {}
}
