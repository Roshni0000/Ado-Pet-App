package com.example.petadoption.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.petadoption.R;
import com.example.petadoption.adapters.NotesAdapter;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.HashMap;

public class PetNotesActivity extends AppCompatActivity {

    private static HashMap<Integer, ArrayList<String>> petNotesMap = new HashMap<>();
    private ArrayList<String> notesList;
    private NotesAdapter adapter;
    private RecyclerView recyclerView;
    private LinearLayout emptyStateView;
    private int petId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pet_notes);

        // Get pet ID from intent (default to 0 if not provided)
        petId = getIntent().getIntExtra("pet_id", 0);

        // Initialize views
        recyclerView = findViewById(R.id.notes_recycler_view);
        emptyStateView = findViewById(R.id.empty_state);
        FloatingActionButton fab = findViewById(R.id.fabAddNote);

        // Get or create notes list for this pet
        notesList = petNotesMap.get(petId);
        if (notesList == null) {
            notesList = new ArrayList<>();
            petNotesMap.put(petId, notesList);
        }

        // Setup RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new NotesAdapter(this, notesList, new NotesAdapter.NoteListener() {
            @Override
            public void onEdit(int position, String currentNote) {
                showAddEditDialog(position, currentNote);
            }

            @Override
            public void onDelete(int position) {
                deleteNote(position);
            }
        });
        recyclerView.setAdapter(adapter);

        // Setup swipe to delete
        setupSwipeToDelete();

        // Update empty state visibility
        updateEmptyState();

        // FAB click listener
        fab.setOnClickListener(v -> showAddEditDialog(-1, ""));
    }

    /**
     * Shows dialog to add or edit a note
     */
    private void showAddEditDialog(int position, String currentNote) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(position == -1 ? "Add New Note" : "Edit Note");

        // Create input field
        final EditText input = new EditText(this);
        input.setText(currentNote);
        input.setHint("Enter your note here...");
        input.setPadding(50, 40, 50, 40);
        input.setMinLines(3);
        input.setMaxLines(6);
        builder.setView(input);

        builder.setPositiveButton("Save", (dialog, which) -> {
            String noteText = input.getText().toString().trim();
            if (!noteText.isEmpty()) {
                if (position == -1) {
                    // Add new note
                    notesList.add(noteText);
                    adapter.notifyItemInserted(notesList.size() - 1);
                    recyclerView.smoothScrollToPosition(notesList.size() - 1);
                    Toast.makeText(this, "Note added successfully", Toast.LENGTH_SHORT).show();
                } else {
                    // Edit existing note
                    notesList.set(position, noteText);
                    adapter.notifyItemChanged(position);
                    Toast.makeText(this, "Note updated successfully", Toast.LENGTH_SHORT).show();
                }
                petNotesMap.put(petId, notesList);
                updateEmptyState();
            } else {
                Toast.makeText(this, "Note cannot be empty", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());

        AlertDialog dialog = builder.create();
        dialog.show();
    }

    /**
     * Deletes a note with confirmation
     */
    private void deleteNote(int position) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Note")
                .setMessage("Are you sure you want to delete this note?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    notesList.remove(position);
                    adapter.notifyItemRemoved(position);
                    petNotesMap.put(petId, notesList);
                    updateEmptyState();
                    Toast.makeText(this, "Note deleted", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    /**
     * Setup swipe to delete functionality
     */
    private void setupSwipeToDelete() {
        ItemTouchHelper.SimpleCallback simpleCallback = new ItemTouchHelper.SimpleCallback(
                0,
                ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {

            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView,
                                  @NonNull RecyclerView.ViewHolder viewHolder,
                                  @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();

                // Show confirmation before deleting
                new AlertDialog.Builder(PetNotesActivity.this)
                        .setTitle("Delete Note")
                        .setMessage("Are you sure you want to delete this note?")
                        .setPositiveButton("Delete", (dialog, which) -> {
                            notesList.remove(position);
                            adapter.notifyItemRemoved(position);
                            petNotesMap.put(petId, notesList);
                            updateEmptyState();
                            Toast.makeText(PetNotesActivity.this, "Note deleted", Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton("Cancel", (dialog, which) -> {
                            // Restore the item if cancelled
                            adapter.notifyItemChanged(position);
                        })
                        .setOnCancelListener(dialog -> {
                            // Restore the item if dialog is dismissed
                            adapter.notifyItemChanged(position);
                        })
                        .show();
            }
        };

        ItemTouchHelper itemTouchHelper = new ItemTouchHelper(simpleCallback);
        itemTouchHelper.attachToRecyclerView(recyclerView);
    }

    /**
     * Updates empty state visibility based on notes list
     */
    private void updateEmptyState() {
        if (notesList.isEmpty()) {
            emptyStateView.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            emptyStateView.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(R.anim.slide_in_down, R.anim.slide_down);
    }
}