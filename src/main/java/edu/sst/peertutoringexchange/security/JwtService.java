package edu.sst.peertutoringexchange.security;

import edu.sst.peertutoringexchange.entity.Account;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

@Service
public class JwtService {
    private final SecretKey key;

    public JwtService(@Value("${app.jwt.secret:peer-tutoring-exchange-development-secret-key-32}") String secret) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String generate(Account account) {
        return Jwts.builder().subject(account.getEmail()).claim("role",account.getRole().name())
                .issuedAt(Date.from(Instant.now())).expiration(Date.from(Instant.now().plusSeconds(86400)))
                .signWith(key).compact();
    }
    public io.jsonwebtoken.Claims parse(String token) {
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
    }
}
