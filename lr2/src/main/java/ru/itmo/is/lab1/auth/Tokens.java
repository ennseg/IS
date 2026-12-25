package ru.itmo.is.lab1.auth;

import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.*;
import com.nimbusds.jwt.*;
import java.time.Instant;
import java.util.Date;

final class Tokens {
    static String issue(String login) throws JOSEException {
        var claims = new JWTClaimsSet.Builder().subject(login).issuer("route-is")
                .expirationTime(Date.from(Instant.now().plusSeconds(3600))).build();
        var jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claims);
        jwt.sign(new MACSigner(Secrets.read("ROUTE_JWT_KEY")));
        return jwt.serialize();
    }

    static String login(String token) {
        byte[] key = Secrets.read("ROUTE_JWT_KEY");
        try {
            var jwt = SignedJWT.parse(token);
            if (!JWSAlgorithm.HS256.equals(jwt.getHeader().getAlgorithm()) || !jwt.verify(new MACVerifier(key))) return null;
            var claims = jwt.getJWTClaimsSet();
            if (!"route-is".equals(claims.getIssuer()) || !claims.getExpirationTime().after(new Date())) return null;
            return claims.getSubject();
        } catch (Exception invalidToken) {
            return null;
        }
    }
    private Tokens() {}
}
