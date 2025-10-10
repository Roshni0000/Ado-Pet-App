package com.example.petadoption.activities;

import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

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
                    // Make the bottom sheet visible and animate it
                    bottomSheetContainer.setVisibility(View.VISIBLE);
                    Animation slideInFromBottom = AnimationUtils.loadAnimation(WelcomeActivity.this, R.anim.slide_in_from_bottom);
                    bottomSheetContainer.startAnimation(slideInFromBottom);
                }
            }
        });
    }
}
