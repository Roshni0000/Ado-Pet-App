package com.example.petadoption.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.ImageButton;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.example.petadoption.R;

public class WelcomeActivity extends AppCompatActivity {

    private View bottomSheetContainer;
    private Button adoptButton;
    private ImageButton mapButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_welcome);

        bottomSheetContainer = findViewById(R.id.bottom_sheet_container);
        adoptButton = findViewById(R.id.adopt_button);
        mapButton = findViewById(R.id.map_button);

        adoptButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (bottomSheetContainer.getVisibility() == View.GONE) {
                    bottomSheetContainer.setVisibility(View.VISIBLE);
                    Animation slideInFromBottom = AnimationUtils.loadAnimation(WelcomeActivity.this, R.anim.slide_in_from_bottom);
                    bottomSheetContainer.startAnimation(slideInFromBottom);
                }
            }
        });

        mapButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(WelcomeActivity.this, MapActivity.class);
                intent.putExtra("city", "Mumbai"); // Example: Pass a default city
                startActivity(intent);
                overridePendingTransition(R.anim.slide_up, R.anim.slide_out_up);
            }
        });

        CardView dogCard = findViewById(R.id.dog_category_card);
        dogCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(WelcomeActivity.this, PetListActivity.class);
                intent.putExtra("category", "Dog");
                startActivity(intent);
                overridePendingTransition(R.anim.slide_up, R.anim.slide_out_up);
            }
        });

        CardView catCard = findViewById(R.id.cat_category_card);
        catCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(WelcomeActivity.this, PetListActivity.class);
                intent.putExtra("category", "Cat");
                startActivity(intent);
                overridePendingTransition(R.anim.slide_up, R.anim.slide_out_up);
            }
        });
    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(R.anim.slide_in_down, R.anim.slide_down);
    }
}