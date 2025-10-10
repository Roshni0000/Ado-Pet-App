package com.example.petadoption.activities;

import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import android.content.Intent;

import com.example.petadoption.R;

public class WelcomeActivity extends AppCompatActivity {

    private View bottomSheetContainer;
    private Button adoptButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_welcome);

        bottomSheetContainer = findViewById(R.id.bottom_sheet_container);
        adoptButton = findViewById(R.id.adopt_button);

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

        CardView dogCard = findViewById(R.id.dog_category_card);
        dogCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(WelcomeActivity.this, PetListActivity.class);
                intent.putExtra("category", "Dog");
                startActivity(intent);
            }
        });

        CardView catCard = findViewById(R.id.cat_category_card);
        catCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(WelcomeActivity.this, PetListActivity.class);
                intent.putExtra("category", "Cat");
                startActivity(intent);
            }
        });
    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(R.anim.slide_in_down, R.anim.slide_down);
    }
}
