package com.ruan.jobagent.dto.auth;

public class LoginResponse {

    private final String message;
    private final String token;
    private final String tokenType;
    private final long expiresInSeconds;
    private final String email;

    public LoginResponse(
            String message,
            String token,
            String tokenType,
            long expiresInSeconds,
            String email) {
        this.message = message;
        this.token = token;
        this.tokenType = tokenType;
        this.expiresInSeconds = expiresInSeconds;
        this.email = email;
    }

    public String getMessage() {
        return message;
    }

    public String getToken() {
        return token;
    }

    public String getTokenType() {
        return tokenType;
    }

    public long getExpiresInSeconds() {
        return expiresInSeconds;
    }

    public String getEmail() {
        return email;
    }
}
