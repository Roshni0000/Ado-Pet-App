package com.example.petadoption.models;

public class UserModel {
    private String name;
    private String email;

    // Required empty constructor for Firestore
    public UserModel() {}

    public UserModel(String name, String email) {
        this.name = name;
        this.email = email;
    }

    public String getName() { return name; }
    public String getEmail() { return email; }
}

