package com.ruan.jobagent.service;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.ruan.jobagent.entity.UserAccount;
import com.ruan.jobagent.exception.AuthenticationRequiredException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

@Service
public class JwtService {

    private static final int MINIMUM_SECRET_BYTES = 32;

    private final Algorithm algorithm;
    private final JWTVerifier verifier;
    private final long expirationSeconds;

    public JwtService(
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.expiration-seconds}") long expirationSeconds) {
        if (secret == null || secret.isBlank()) {
            throw new IllegalStateException("JWT_SECRET未配置，无法启动应用");
        }
        if (secret.getBytes(StandardCharsets.UTF_8).length < MINIMUM_SECRET_BYTES) {
            throw new IllegalStateException("JWT_SECRET安全强度不足，至少需要32字节");
        }
        if (expirationSeconds <= 0) {
            throw new IllegalStateException("JWT有效期配置必须大于0秒");
        }

        this.algorithm = Algorithm.HMAC256(secret);
        this.verifier = JWT.require(algorithm).build();
        this.expirationSeconds = expirationSeconds;
    }

    public String generateToken(UserAccount userAccount) {
        Instant issuedAt = Instant.now();
        Instant expiresAt = issuedAt.plusSeconds(expirationSeconds);

        return JWT.create()
                .withSubject(userAccount.getId().toString())
                .withClaim("email", userAccount.getEmail())
                .withIssuedAt(Date.from(issuedAt))
                .withExpiresAt(Date.from(expiresAt))
                .sign(algorithm);
    }

    public JwtPrincipal verifyToken(String token) {
        try {
            DecodedJWT decodedJwt = verifier.verify(token);
            String subject = decodedJwt.getSubject();
            String email = decodedJwt.getClaim("email").asString();

            if (subject == null || subject.isBlank() || email == null || email.isBlank()) {
                throw authenticationRequired();
            }

            long userId = Long.parseLong(subject);
            if (userId <= 0) {
                throw authenticationRequired();
            }

            return new JwtPrincipal(userId, email);
        } catch (JWTVerificationException | NumberFormatException error) {
            throw authenticationRequired();
        }
    }

    public long getExpirationSeconds() {
        return expirationSeconds;
    }

    private AuthenticationRequiredException authenticationRequired() {
        return new AuthenticationRequiredException("请先登录或登录已过期");
    }

    public record JwtPrincipal(long userId, String email) {
    }
}
