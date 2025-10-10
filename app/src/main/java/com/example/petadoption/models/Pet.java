package com.example.petadoption.models;

public class Pet {
    public int id;
    public String name;
    public String species;
    public String breed;
    public int age;
    public String gender;
    public String description;
    public int imageUrl;

    public Pet(int id, String name, String species, String breed, int age, String gender, String description, int imageUrl) {
        this.id = id;
        this.name = name;
        this.species = species;
        this.breed = breed;
        this.age = age;
        this.gender = gender;
        this.description = description;
        this.imageUrl = imageUrl;
    }
}
