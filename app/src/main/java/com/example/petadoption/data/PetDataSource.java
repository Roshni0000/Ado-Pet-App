package com.example.petadoption.data;

import com.example.petadoption.R;
import com.example.petadoption.models.Pet;

import java.util.ArrayList;
import java.util.List;

public class PetDataSource {
    public static List<Pet> getDummyPets() {
        ArrayList<Pet> pets = new ArrayList<>();
        pets.add(new Pet(1, "Buddy", "Dog", "Golden Retriever", 2, "Male", "Friendly and playful", R.drawable.dog));
        pets.add(new Pet(2, "Lucy", "Cat", "Siamese", 1, "Female", "Loves to cuddle", R.drawable.cat));
        pets.add(new Pet(3, "Max", "Dog", "German Shepherd", 3, "Male", "Loyal and protective", R.drawable.dog));
        pets.add(new Pet(4, "Misty", "Cat", "Persian", 2, "Female", "Calm and gentle", R.drawable.cat));
        pets.add(new Pet(5, "Charlie", "Dog", "Beagle", 1, "Male", "Curious and energetic", R.drawable.dog));
        return pets;
    }
}
