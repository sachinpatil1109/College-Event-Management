package com.example.sachincem;

public class User {
    public String name, email, password, role;

    public User() {
        // Default constructor required for Firebase
    }

    public User(String name, String email, String password, String role) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
    }
}
