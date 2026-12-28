package com.pacsonmusicschool.backend.security;

import com.pacsonmusicschool.backend.auth.refreshToken.RefreshToken;
import com.pacsonmusicschool.backend.auth.refreshToken.RefreshTokenRepository;
import com.pacsonmusicschool.backend.user.account.Account;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;
import java.util.Map;

@Component
public class JwtUtils {

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Value("${app.jwt.secret}")
    String secretKey;

    @Value("${app.jwt.access.token}")
    long accessExpiration;

    @Value("${app.jwt.refresh.token}")
    long refreshExpiration;

    private Jws<Claims> parse(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token);
    }

    public String generateAccessToken(Account account) {
        return generateToken(account, "access", accessExpiration);
    }

    public String generateRefreshToken(Account account) {
        return generateToken(account, "refresh", refreshExpiration);
    }

    public boolean isValid(String token) {
        Date tokenExpiration = parse(token).getPayload().getExpiration();
        return tokenExpiration.after(new Date());
    }

    private Claims getTokenBody(String token) {
        return parse(token).getPayload();
    }

    public String getSubject(String token) {
        return getTokenBody(token).getSubject();
    }

    public String getTokenType(String token) {
        return getTokenBody(token).get("tokenType").toString();
    }

    private SecretKey getSigningKey() {
        byte[] keyBites = secretKey.getBytes();
        return Keys.hmacShaKeyFor(keyBites);
    }

    private String generateToken(Account account, String tokenType, long expiration) {
        Map<String, Object> claims = getClaims(account, tokenType);
        String subject = account.getEmail();

        return Jwts.builder()
                .claims(claims)
                .subject(subject)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSigningKey(), Jwts.SIG.HS256)
                .compact();
    }

    public void saveRefreshToken(Account account, String token) {
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setAccount(account);
        refreshToken.setToken(token);
        refreshToken.setExpiresAt(Instant.now().plusMillis(refreshExpiration)); // 7 jours
        refreshToken.setRevoked(false);
        refreshTokenRepository.save(refreshToken);
    }

    private Map<String, Object> getClaims(Account account, String tokenType) {
        return Map.of(
                "accountId", account.getId(),
                "role", account.getRole(),
                "tokenType", tokenType);
    }
}
