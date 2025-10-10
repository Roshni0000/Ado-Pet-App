package com.example.petadoption.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import com.example.petadoption.R;
import com.example.petadoption.data.PetDataSource;
import com.example.petadoption.models.Pet;

public class DetailsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_details);

        int petId = getIntent().getIntExtra("petId", -1);
        Pet pet = PetDataSource.getDummyPets().stream()
                .filter(p -> p.id == petId)
                .findFirst()
                .orElse(null);

        View detailsContent = findViewById(R.id.details_content);
        TextView notFoundText = findViewById(R.id.pet_not_found_text);

        if (pet != null) {
            detailsContent.setVisibility(View.VISIBLE);
            notFoundText.setVisibility(View.GONE);

            ImageView petImage = findViewById(R.id.pet_image_detail);
            TextView petName = findViewById(R.id.pet_name_detail);
            TextView petBreed = findViewById(R.id.pet_breed_detail);
            TextView petAgeGender = findViewById(R.id.pet_age_gender_detail);
            TextView petDescription = findViewById(R.id.pet_description_detail);

            petImage.setImageResource(pet.imageUrl);
            petName.setText(pet.name);
            petBreed.setText(String.format("%s | %s", pet.species, pet.breed));
            petAgeGender.setText(String.format("Age: %d | Gender: %s", pet.age, pet.gender));
            petDescription.setText(pet.description);

        } else {
            detailsContent.setVisibility(View.GONE);
            notFoundText.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(R.anim.slide_in_down, R.anim.slide_down);
    }
}
