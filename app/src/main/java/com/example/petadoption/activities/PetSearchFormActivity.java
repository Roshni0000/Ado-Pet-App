package com.example.petadoption.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.petadoption.R;
import com.example.petadoption.utils.FirestoreHelper;

public class PetSearchFormActivity extends AppCompatActivity {

    Spinner spinnerLocation, spinnerSize, spinnerAge;
    RadioGroup radioGender;
    RadioButton radioMale, radioFemale;
    Button btnFindPet;
    ImageView imgPetPreview;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pet_search_form);

        // Initialize form views
        spinnerLocation = findViewById(R.id.spinnerLocationForm);
        spinnerSize = findViewById(R.id.spinnerSizeForm);
        spinnerAge = findViewById(R.id.spinnerAgeForm);
        radioGender = findViewById(R.id.radioGenderForm);
        radioMale = findViewById(R.id.radioMaleForm);
        radioFemale = findViewById(R.id.radioFemaleForm);
        btnFindPet = findViewById(R.id.btnFindPetForm);
        imgPetPreview = findViewById(R.id.imgPetForm);

        // Setup spinners
        setupSpinners();

        // Handle button click with confirmation dialog
        btnFindPet.setOnClickListener(v -> {
            FirestoreHelper helper = new FirestoreHelper();
            String selectedCity = spinnerLocation.getSelectedItem().toString();
            helper.addPetSearch(selectedCity);

            String location = spinnerLocation.getSelectedItem().toString();
            String size = spinnerSize.getSelectedItem().toString();
            String age = spinnerAge.getSelectedItem().toString();
            String gender = "";

            int selectedId = radioGender.getCheckedRadioButtonId();
            if (selectedId == R.id.radioMaleForm) {
                gender = "Male";
            } else if (selectedId == R.id.radioFemaleForm) {
                gender = "Female";
            }

            // Validate fields
            if (location.equals("Select Location") || size.equals("Select Size") ||
                    age.equals("Select Age") || gender.isEmpty()) {
                Toast.makeText(this, "Please fill all fields!", Toast.LENGTH_SHORT).show();
            } else {
                showConfirmationDialog(location, gender, size, age);
            }
        });
    }

    private void setupSpinners() {
        // Location Spinner
        String[] locations = {"Select Location", "Mumbai", "Delhi", "Bangalore",
                "Chennai", "Kolkata", "Pune", "Hyderabad"};
        ArrayAdapter<String> locationAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, locations);
        locationAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerLocation.setAdapter(locationAdapter);

        // Size Spinner
        String[] sizes = {"Select Size", "Small", "Medium", "Large"};
        ArrayAdapter<String> sizeAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, sizes);
        sizeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSize.setAdapter(sizeAdapter);

        // Age Spinner
        String[] ages = {"Select Age", "Young", "Adult", "Senior"};
        ArrayAdapter<String> ageAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, ages);
        ageAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerAge.setAdapter(ageAdapter);
    }

    private void showConfirmationDialog(String location, String gender, String size, String age) {
        String message = "Location: " + location + "\n" +
                "Gender: " + gender + "\n" +
                "Size: " + size + "\n" +
                "Age: " + age;

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Confirm Pet Search");
        builder.setMessage(message);

        builder.setPositiveButton("SEARCH ON MAP", (dialog, which) -> {
            Intent intent = new Intent(PetSearchFormActivity.this, MapActivity.class);
            intent.putExtra("city", location);
            intent.putExtra("details", gender + ", " + size + ", " + age);
            startActivity(intent);
        });

        builder.setNegativeButton("CANCEL", (dialog, which) -> dialog.dismiss());

        AlertDialog dialog = builder.create();
        dialog.show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(0xFFE64A19);
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(0xFF9E9E9E);
    }
}
