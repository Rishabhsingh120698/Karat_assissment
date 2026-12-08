package com.discover.authorization.security.dto;

public class LoginResponse {

    private String tokenType;
    private String accessToken;
    private long expiresInSeconds;
    private Long userId;
    private String username;
    private String email;
    private String role;

    public LoginResponse(String tokenType, String accessToken, long expiresInSeconds,
                         Long userId, String username, String email, String role) {
        this.tokenType = tokenType;
        this.accessToken = accessToken;
        this.expiresInSeconds = expiresInSeconds;
        this.userId = userId;
        this.username = username;
        this.email = email;
        this.role = role;
    }

    public String getTokenType() { return tokenType; }
    public String getAccessToken() { return accessToken; }
    public long getExpiresInSeconds() { return expiresInSeconds; }
    public Long getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getRole() { return role; }
}
