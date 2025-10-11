package com.example.petadoption.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.petadoption.R;
import com.example.petadoption.utils.ApiConstants;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class BreedDetailsActivity extends AppCompatActivity {

    private TextView tvPetName, tvPetBreedAge, tvAboutMe;
    private ImageView ivPetImage;
    private Button adoptButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_breed_details);

        // Bind views
        tvPetName = findViewById(R.id.pet_name);
        tvPetBreedAge = findViewById(R.id.pet_breed_age);
        tvAboutMe = findViewById(R.id.about_me_text);
        ivPetImage = findViewById(R.id.pet_image);
        adoptButton = findViewById(R.id.adopt_button);

        String breed = getIntent().getStringExtra("breed");
        String category = getIntent().getStringExtra("category"); // Dog or Cat

        if (breed == null || category == null) {
            Toast.makeText(this, "Breed info not available", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        fetchBreedInfo(breed, category);

        adoptButton.setOnClickListener(v -> {
            Toast.makeText(this, "Adoption feature coming soon!", Toast.LENGTH_SHORT).show();
        });

        ImageView backButton = findViewById(R.id.back_button);
        backButton.setOnClickListener(v -> finish());
    }

    private void fetchBreedInfo(String breedName, String category) {
        new Thread(() -> {
            try {
                String baseUrl = "Dog".equals(category) ? ApiConstants.DOG_API_BASE_URL : ApiConstants.CAT_API_BASE_URL;
                String apiKey = "Dog".equals(category) ? ApiConstants.DOG_API_KEY : ApiConstants.CAT_API_KEY;
                String url = baseUrl + breedName.replace(" ", "%20");

                URL urlObj = new URL(url);
                HttpURLConnection conn = (HttpURLConnection) urlObj.openConnection();
                conn.setRequestProperty("x-api-key", apiKey);

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) response.append(line);
                reader.close();

                JSONArray jsonArray = new JSONArray(response.toString());
                if (jsonArray.length() > 0) {
                    JSONObject breedObj = jsonArray.getJSONObject(0);
                    String name = breedObj.getString("name");
                    String temperament = breedObj.optString("temperament", "N/A");
                    String lifeSpan = breedObj.optString("life_span", "N/A");
                    String imageUrl = breedObj.optJSONObject("image") != null ?
                            breedObj.getJSONObject("image").getString("url") : "";

                    // Update UI on main thread
                    runOnUiThread(() -> {
                        tvPetName.setText(name);
                        tvPetBreedAge.setText(category + " · " + lifeSpan + " · " + temperament);
                        if (!imageUrl.isEmpty())
                            Glide.with(this).load(imageUrl).into(ivPetImage);
                        tvAboutMe.setText(name + " is a " + temperament.toLowerCase() +
                                " " + category.toLowerCase() + " with an average lifespan of " + lifeSpan + ".");
                    });
                } else {
                    runOnUiThread(() -> Toast.makeText(this, "Breed info not found", Toast.LENGTH_SHORT).show());
                }
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> Toast.makeText(this, "Error fetching breed info", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }
}
