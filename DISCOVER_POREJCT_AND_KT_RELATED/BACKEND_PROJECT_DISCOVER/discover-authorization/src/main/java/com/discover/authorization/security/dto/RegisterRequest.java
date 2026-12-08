package com.discover.authorization.security.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RegisterRequest {

    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 80, message = "Username must contain 3 to 80 characters")
    private String username;

    @NotBlank(message = "Email is required")
    @Email(message = "A valid email address is required")
    @Size(max = 160, message = "Email cannot exceed 160 characters")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 10, max = 72, message = "Password must contain 10 to 72 characters")
    private String password;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
