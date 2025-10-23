package com.example.petadoption.activities;

import com.google.firebase.auth.FirebaseAuth;
import android.content.Intent;
import android.widget.Toast;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.ImageButton;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import com.example.petadoption.R;

public class WelcomeActivity extends AppCompatActivity {

    private static final String EXTRA_CATEGORY = "category";
    private static final String TAG = "WelcomeActivity";
    private View bottomSheetContainer;
    private Button getStartedButton;
    private ImageButton mapButton;  // Changed to ImageButton
    private ImageButton filterButton; // Changed to ImageButton
    private ImageButton logoutButton;
    private Button btnViewNotesWelcome;
    private CardView dogCard;
    private CardView catCard;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            setContentView(R.layout.activity_welcome);
            Log.d(TAG, "WelcomeActivity layout inflated");
        } catch (Exception e) {
            Log.e(TAG, "Error inflating layout", e);
            finish();
            return;
        }

        // Initialize views and listeners
        if (!initViews()) {
            Log.e(TAG, "Failed to initialize views");
            finish();
            return;
        }

        setupListeners();

        // Initially hide bottom sheet
        if (bottomSheetContainer != null) {
            bottomSheetContainer.setVisibility(View.GONE);
        }
    }

    /**
     * Initializes all views.
     */
    private boolean initViews() {
        try {
            bottomSheetContainer = findViewById(R.id.bottom_sheet_container);
            getStartedButton = findViewById(R.id.get_started_button);
            mapButton = findViewById(R.id.map_button);  // Now correctly as ImageButton
            filterButton = findViewById(R.id.filter_button);  // Now correctly as ImageButton
            logoutButton = findViewById(R.id.logout_button);
            btnViewNotesWelcome = findViewById(R.id.btn_view_notes_welcome);
            dogCard = findViewById(R.id.dog_category_card);
            catCard = findViewById(R.id.cat_category_card);

            // Log what was found
            Log.d(TAG, "bottomSheetContainer found: " + (bottomSheetContainer != null));
            Log.d(TAG, "getStartedButton found: " + (getStartedButton != null));
            Log.d(TAG, "mapButton found: " + (mapButton != null));
            Log.d(TAG, "filterButton found: " + (filterButton != null));
            Log.d(TAG, "logoutButton found: " + (logoutButton != null));
            Log.d(TAG, "btnViewNotesWelcome found: " + (btnViewNotesWelcome != null));
            Log.d(TAG, "dogCard found: " + (dogCard != null));
            Log.d(TAG, "catCard found: " + (catCard != null));

            // Check if all required views are present
            if (bottomSheetContainer == null || getStartedButton == null ||
                    mapButton == null || filterButton == null ||
                    btnViewNotesWelcome == null || dogCard == null || catCard == null) {
                Log.e(TAG, "One or more views are null");
                return false;
            }

            Log.d(TAG, "All views initialized successfully");
            return true;
        } catch (Exception e) {
            Log.e(TAG, "Error initializing views", e);
            return false;
        }
    }

    /**
     * Sets up all button and card listeners.
     */
    private void setupListeners() {
        try {
            // "Get Started" button click listener
            getStartedButton.setOnClickListener(v -> showBottomSheet());

            // Map button click listener
            mapButton.setOnClickListener(v -> {
                try {
                    Intent intent = new Intent(WelcomeActivity.this, PetSearchFormActivity.class);
                    startActivity(intent);
                    Log.d(TAG, "Started PetSearchFormActivity");
                } catch (Exception e) {
                    Log.e(TAG, "Error starting PetSearchFormActivity", e);
                }
            });

            // Filter button click listener
            filterButton.setOnClickListener(v -> openFilterDialog());

            logoutButton.setOnClickListener(v -> {
                FirebaseAuth.getInstance().signOut();  // Clears current session
                Toast.makeText(WelcomeActivity.this, "Logged out successfully", Toast.LENGTH_SHORT).show();

                Intent intent = new Intent(WelcomeActivity.this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            });

            // View notes button click listener
            btnViewNotesWelcome.setOnClickListener(v -> {
                try {
                    Intent intent = new Intent(WelcomeActivity.this, PetNotesActivity.class);
                    intent.putExtra("pet_id", 0); // Default pet ID
                    startActivity(intent);
                    Log.d(TAG, "Started PetNotesActivity");
                } catch (Exception e) {
                    Log.e(TAG, "Error starting PetNotesActivity", e);
                }
            });

            // Dog category card click listener
            dogCard.setOnClickListener(v -> openPetList("Dog"));

            // Cat category card click listener
            catCard.setOnClickListener(v -> openPetList("Cat"));

            Log.d(TAG, "All listeners setup successfully");
        } catch (Exception e) {
            Log.e(TAG, "Error setting up listeners", e);
        }
    }

    /**
     * Shows the bottom sheet with animation.
     */
    private void showBottomSheet() {
        try {
            if (bottomSheetContainer != null && bottomSheetContainer.getVisibility() == View.GONE) {
                bottomSheetContainer.setVisibility(View.VISIBLE);

                try {
                    Animation slideInFromBottom = AnimationUtils.loadAnimation(
                            this,
                            R.anim.slide_in_from_bottom
                    );
                    bottomSheetContainer.startAnimation(slideInFromBottom);
                    Log.d(TAG, "Bottom sheet animation started");
                } catch (Exception e) {
                    Log.e(TAG, "Animation resource missing: slide_in_from_bottom", e);
                    // Bottom sheet is still visible, just without animation
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error showing bottom sheet", e);
        }
    }

    /**
     * Opens the filter dialog fragment.
     */
    private void openFilterDialog() {
        try {
            FilterDialogFragment filterDialog = new FilterDialogFragment();
            filterDialog.show(getSupportFragmentManager(), "filter_dialog");
            Log.d(TAG, "Filter dialog shown");
        } catch (Exception e) {
            Log.e(TAG, "Error showing FilterDialogFragment", e);
        }
    }

    /**
     * Opens the pet list activity for the given category.
     *
     * @param category The pet category ("Dog" or "Cat").
     */
    private void openPetList(String category) {
        try {
            Intent intent = new Intent(WelcomeActivity.this, PetListActivity.class);
            intent.putExtra(EXTRA_CATEGORY, category);
            startActivity(intent);
            Log.d(TAG, "Started PetListActivity with category: " + category);
        } catch (Exception e) {
            Log.e(TAG, "Error starting PetListActivity", e);
        }
    }

    @Override
    public void finish() {
        super.finish();
    }
}