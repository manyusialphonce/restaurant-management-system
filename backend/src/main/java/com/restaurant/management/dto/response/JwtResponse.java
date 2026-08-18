package com.restaurant.management.dto.response;

public class JwtResponse {

    private final String token;
    private final String tokenType = "Bearer";
    private final Long id;
    private final String username;
    private final String fullName;
    private final String role;

    public JwtResponse(String token, Long id, String username, String fullName, String role) {
        this.token = token;
        this.id = id;
        this.username = username;
        this.fullName = fullName;
        this.role = role;
    }

    public String getToken() {
        return token;
    }

    public String getTokenType() {
        return tokenType;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getFullName() {
        return fullName;
    }

    public String getRole() {
        return role;
    }
}
