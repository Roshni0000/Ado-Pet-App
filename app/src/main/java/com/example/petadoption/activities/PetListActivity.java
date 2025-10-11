package com.example.petadoption.activities;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Spannable;
import android.text.SpannableStringBuilder;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.petadoption.R;
import com.example.petadoption.adapters.PetListAdapter;
import com.example.petadoption.data.PetDataSource;
import com.example.petadoption.models.Pet;

import java.util.List;
import java.util.stream.Collectors;

public class PetListActivity extends AppCompatActivity implements PetListAdapter.OnPetClickListener {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pet_list);

        String category = getIntent().getStringExtra("category");
        String filterBreed = getIntent().getStringExtra("filter_breed");
        String filterAge = getIntent().getStringExtra("filter_age");
        String filterGender = getIntent().getStringExtra("filter_gender");
        String filterCategory = getIntent().getStringExtra("filter_category");

        if (category != null) {
            filterCategory = category;
        }

        // Set up the styled title
        TextView categoryTitle = findViewById(R.id.category_title);
        String titlePrefix = category != null ? "Pets in category: " : "Filtered Pets: ";
        String titleSuffix = category != null ? category : "Results";
        SpannableStringBuilder titleBuilder = new SpannableStringBuilder(titlePrefix + titleSuffix);

        // Style for the suffix part
        Typeface moreSugarFont = ResourcesCompat.getFont(this, R.font.more_sugar_regular);
        int orangeColor = ContextCompat.getColor(this, R.color.bottom_shape_color);
        titleBuilder.setSpan(new ForegroundColorSpan(orangeColor), titlePrefix.length(), titleBuilder.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        titleBuilder.setSpan(new StyleSpan(Typeface.BOLD), titlePrefix.length(), titleBuilder.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        if (moreSugarFont != null) {
            titleBuilder.setSpan(new com.example.petadoption.utils.CustomTypefaceSpan(moreSugarFont), titlePrefix.length(), titleBuilder.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        // Set the prefix color to black
        titleBuilder.setSpan(new ForegroundColorSpan(android.graphics.Color.BLACK), 0, titlePrefix.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);

        categoryTitle.setText(titleBuilder);

        // Filter pets based on filters
        List<Pet> filteredPets = PetDataSource.getFilteredPets(filterBreed, filterAge, filterGender, filterCategory);

        // Set up RecyclerView
        RecyclerView recyclerView = findViewById(R.id.pets_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        PetListAdapter adapter = new PetListAdapter(this, filteredPets, this);
        recyclerView.setAdapter(adapter);
    }

    @Override
    public void onPetClick(Pet pet) {
        Intent intent = new Intent(this, BreedDetailsActivity.class);
        intent.putExtra("breed", pet.breed);
        intent.putExtra("category", pet.species);
        intent.putExtra("pet_id", String.valueOf(pet.id));
        startActivity(intent);
        overridePendingTransition(R.anim.slide_up, R.anim.slide_out_up);
    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(R.anim.slide_in_down, R.anim.slide_down);
    }
}