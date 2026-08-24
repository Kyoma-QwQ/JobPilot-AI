package com.ruan.jobagent.dto.auth;

public class CurrentUserResponse {

    private final Long id;
    private final String email;
    private final String username;

    public CurrentUserResponse(Long id, String email, String username) {
        this.id = id;
        this.email = email;
        this.username = username;
    }

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getUsername() {
        return username;
    }
}
