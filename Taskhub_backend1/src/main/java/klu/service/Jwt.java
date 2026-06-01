package klu.service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.security.Key;

public class Jwt {
    private static final String SECRET = "mysecretkeymysecretkeymysecretkey123456";
    private static final Key key = Keys.hmacShaKeyFor(SECRET.getBytes());

    public static void validateJWT(String token) {
        Jwts.parserBuilder()
            .setSigningKey(key)
            .build()
            .parseClaimsJws(token);
    }
}
