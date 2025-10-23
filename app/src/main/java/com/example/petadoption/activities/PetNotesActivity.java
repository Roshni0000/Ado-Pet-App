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
import com.example.petadoption.utils.FirestoreHelper;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class PetNotesActivity extends AppCompatActivity {

    private static HashMap<Integer, ArrayList<String>> petNotesMap = new HashMap<>();
    private ArrayList<String> notesList;
    private ArrayList<String> noteIds; // Store Firestore document IDs
    private NotesAdapter adapter;
    private RecyclerView recyclerView;
    private LinearLayout emptyStateView;
    private int petId;
    private FirestoreHelper helper; // Firestore helper instance

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pet_notes);

        petId = getIntent().getIntExtra("pet_id", 0);
        recyclerView = findViewById(R.id.notes_recycler_view);
        emptyStateView = findViewById(R.id.empty_state);
        FloatingActionButton fab = findViewById(R.id.fabAddNote);

        helper = new FirestoreHelper();
        notesList = new ArrayList<>();
        noteIds = new ArrayList<>();

        // Setup RecyclerView and Adapter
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

        setupSwipeToDelete();
        updateEmptyState();

        // Load existing notes from Firestore
        loadNotesFromFirestore();

        // Add note button
        fab.setOnClickListener(v -> showAddEditDialog(-1, ""));
    }

    /**
     * Load notes from Firestore for this user and pet.
     */
    private void loadNotesFromFirestore() {
        helper.getPetNotes(petId, new FirestoreHelper.NotesCallback() {
            @Override
            public void onNotesLoaded(Map<String, String> notesMap) {
                notesList.clear();
                noteIds.clear();

                for (Map.Entry<String, String> entry : notesMap.entrySet()) {
                    noteIds.add(entry.getKey());
                    notesList.add(entry.getValue());
                }

                adapter.notifyDataSetChanged();
                updateEmptyState();
            }

            @Override
            public void onError(Exception e) {
                Toast.makeText(PetNotesActivity.this, "Failed to load notes", Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * Show dialog for adding or editing notes.
     */
    private void showAddEditDialog(int position, String currentNote) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(position == -1 ? "Add New Note" : "Edit Note");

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
                    // Add new note to Firestore
                    helper.addPetNote(petId, noteText, new FirestoreHelper.NoteIdCallback() {
                        @Override
                        public void onNoteAdded(String noteId) {
                            noteIds.add(noteId);
                            notesList.add(noteText);
                            adapter.notifyItemInserted(notesList.size() - 1);
                            recyclerView.smoothScrollToPosition(notesList.size() - 1);
                            Toast.makeText(PetNotesActivity.this, "Note added successfully", Toast.LENGTH_SHORT).show();
                            petNotesMap.put(petId, notesList);
                            updateEmptyState();
                        }

                        @Override
                        public void onError(Exception e) {
                            Toast.makeText(PetNotesActivity.this, "Failed to add note", Toast.LENGTH_SHORT).show();
                        }
                    });
                } else {
                    // Update existing note
                    if (position < noteIds.size()) {
                        String noteId = noteIds.get(position);
                        helper.updatePetNote(noteId, noteText);
                        notesList.set(position, noteText);
                        adapter.notifyItemChanged(position);
                        Toast.makeText(this, "Note updated successfully", Toast.LENGTH_SHORT).show();
                        petNotesMap.put(petId, notesList);
                    } else {
                        Toast.makeText(this, "Error: Invalid note ID", Toast.LENGTH_SHORT).show();
                    }
                }
            } else {
                Toast.makeText(this, "Note cannot be empty", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());
        builder.create().show();
    }

    /**
     * Delete a note (with confirmation).
     */
    private void deleteNote(int position) {
        if (position < 0 || position >= notesList.size()) return;

        new AlertDialog.Builder(this)
                .setTitle("Delete Note")
                .setMessage("Are you sure you want to delete this note?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    String noteId = noteIds.get(position);
                    helper.deletePetNote(noteId);
                    notesList.remove(position);
                    noteIds.remove(position);
                    adapter.notifyItemRemoved(position);
                    petNotesMap.put(petId, notesList);
                    updateEmptyState();
                    Toast.makeText(this, "Note deleted", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    /**
     * Swipe to delete handler.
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
                new AlertDialog.Builder(PetNotesActivity.this)
                        .setTitle("Delete Note")
                        .setMessage("Are you sure you want to delete this note?")
                        .setPositiveButton("Delete", (dialog, which) -> deleteNote(position))
                        .setNegativeButton("Cancel", (dialog, which) -> adapter.notifyItemChanged(position))
                        .setOnCancelListener(dialog -> adapter.notifyItemChanged(position))
                        .show();
            }
        };

        new ItemTouchHelper(simpleCallback).attachToRecyclerView(recyclerView);
    }

    /**
     * Update the empty state view.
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
