package com.example.sweet.data.dto;

public class RegisterRequest {
    public String username;
    public String email;
    public String password;

    public RegisterRequest(String fullName, String email, String password) {
        this.username = fullName;
        this.email = email;
        this.password = password;
    }
}
