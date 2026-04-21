package com.duoc.backend.dto.request;

public class LoginRequest {
    // DTO para desacoplar el login de la entidad User y deja explicito el contrato de autenticacion.
    private String username;
    private String password;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
