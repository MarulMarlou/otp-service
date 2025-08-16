package com.example.otp.util;

import com.example.otp.model.User;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;

import java.security.Key;
import java.util.Date;

public class JwtUtil {
    private static final long EXPIRATION_MINUTES = Long.parseLong(com.example.otp.config.AppConfig.get("jwt.expiration-minutes"));
    private static final String SECRET = com.example.otp.config.AppConfig.get("jwt.secret");
    private static final Key key = Keys.hmacShaKeyFor(SECRET.getBytes());

    public static String generateToken(User user) {
        long nowMillis = System.currentTimeMillis();
        long expMillis = nowMillis + EXPIRATION_MINUTES * 60 * 1000;
        return Jwts.builder()
                .setSubject(user.getLogin())
                .claim("role", user.getRole().name())
                .setIssuedAt(new Date(nowMillis))
                .setExpiration(new Date(expMillis))
                .signWith(key)
                .compact();
    }

    public static Jws<Claims> parseToken(String token) throws JwtException {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token);
    }
}