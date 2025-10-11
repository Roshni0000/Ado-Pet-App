package com.example.petadoption.data;

import com.example.petadoption.R;
import com.example.petadoption.models.Pet;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class PetDataSource {
    public static List<Pet> getDummyPets() {
        ArrayList<Pet> pets = new ArrayList<>();
        pets.add(new Pet(1, "Buddy", "Dog", "Golden Retriever", 2, "Male", "Friendly and playful", R.drawable.dog, "New York"));
        pets.add(new Pet(2, "Lucy", "Cat", "Siamese", 1, "Female", "Loves to cuddle", R.drawable.cat, "Los Angeles"));
        pets.add(new Pet(3, "Max", "Dog", "German Shepherd", 3, "Male", "Loyal and protective", R.drawable.dog, "Chicago"));
        pets.add(new Pet(4, "Misty", "Cat", "Persian", 2, "Female", "Calm and gentle", R.drawable.cat, "Houston"));
        pets.add(new Pet(5, "Charlie", "Dog", "Beagle", 1, "Male", "Curious and energetic", R.drawable.dog, "Phoenix"));
        return pets;
    }

    public static List<Pet> getFilteredPets(String filterBreed, String filterAge, String filterGender, String filterCategory) {
        List<Pet> pets = getDummyPets();
        return pets.stream()
                .filter(pet -> (filterBreed == null || filterBreed.trim().isEmpty() || pet.breed.toLowerCase().contains(filterBreed.toLowerCase())))
                .filter(pet -> {
                    if (filterAge == null || filterAge.trim().isEmpty()) return true;
                    try {
                        int age = Integer.parseInt(filterAge.trim());
                        return pet.age == age;
                    } catch (NumberFormatException e) {
                        return true;
                    }
                })
                .filter(pet -> (filterGender == null || filterGender.trim().isEmpty() || "Any".equals(filterGender) || pet.gender.equalsIgnoreCase(filterGender)))
                .filter(pet -> (filterCategory == null || filterCategory.trim().isEmpty() || "Any".equals(filterCategory) || pet.species.equalsIgnoreCase(filterCategory)))
                .collect(Collectors.toList());
    }
}
