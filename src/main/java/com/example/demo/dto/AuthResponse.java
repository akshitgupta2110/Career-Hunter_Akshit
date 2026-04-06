package com.example.demo.dto;

public class AuthResponse {
    private UserResponse user;
    private String token;
    private String message;

    public AuthResponse() {
    }

    public AuthResponse(UserResponse user, String token, String message) {
        this.user = user;
        this.token = token;
        this.message = message;
    }

    public UserResponse getUser() {
        return user;
    }

    public void setUser(UserResponse user) {
        this.user = user;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
