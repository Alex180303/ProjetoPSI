package com.example.app.listeners;

public interface LoginListener {
    void onValidateLogin(String token, String nome, String email);
}