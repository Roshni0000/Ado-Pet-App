package com.example.petadoption.utils;

import android.util.Log;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.HashMap;
import java.util.Map;

public class FirestoreHelper {

    private static final String TAG = "FirestoreHelper";
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    private String getCurrentUserId() {
        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            return FirebaseAuth.getInstance().getCurrentUser().getUid();
        }
        return null;
    }

    // ---------------------- ADD PET SEARCH ----------------------
    public void addPetSearch(String city) {
        Map<String, Object> search = new HashMap<>();
        search.put("userId", getCurrentUserId());
        search.put("city", city);
        search.put("date", System.currentTimeMillis());

        db.collection("pet_searches")
                .add(search)
                .addOnSuccessListener(doc -> Log.d(TAG, "Search added"))
                .addOnFailureListener(e -> Log.e(TAG, "Error adding search", e));
    }

    // ---------------------- ADD PET NOTE ----------------------
    public void addPetNote(int petId, String description, NoteIdCallback callback) {
        String uid = getCurrentUserId();
        if (uid == null) {
            Log.e(TAG, "Cannot add note: user not authenticated");
            return;
        }

        Map<String, Object> note = new HashMap<>();
        note.put("userId", uid);
        note.put("petId", petId);
        note.put("description", description);
        note.put("createdAt", System.currentTimeMillis());

        db.collection("pet_notes")
                .add(note)
                .addOnSuccessListener(doc -> {
                    Log.d(TAG, "Note added with ID: " + doc.getId());
                    if (callback != null) callback.onNoteAdded(doc.getId());
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error adding note", e);
                    if (callback != null) callback.onError(e);
                });
    }

    // ---------------------- UPDATE PET NOTE ----------------------
    public void updatePetNote(String noteId, String newDesc) {
        if (noteId == null || noteId.isEmpty()) {
            Log.e(TAG, "Invalid noteId for update");
            return;
        }
        db.collection("pet_notes").document(noteId)
                .update("description", newDesc)
                .addOnSuccessListener(v -> Log.d(TAG, "Note updated"))
                .addOnFailureListener(e -> Log.e(TAG, "Error updating note", e));
    }

    // ---------------------- DELETE PET NOTE ----------------------
    public void deletePetNote(String noteId) {
        if (noteId == null || noteId.isEmpty()) {
            Log.e(TAG, "Invalid noteId for delete");
            return;
        }
        db.collection("pet_notes").document(noteId)
                .delete()
                .addOnSuccessListener(v -> Log.d(TAG, "Note deleted"))
                .addOnFailureListener(e -> Log.e(TAG, "Error deleting note", e));
    }

    // ---------------------- GET NOTES BY PET ID ----------------------
    public void getPetNotes(int petId, NotesCallback callback) {
        String uid = getCurrentUserId();
        if (uid == null) {
            callback.onError(new Exception("User not authenticated"));
            return;
        }

        db.collection("pet_notes")
                .whereEqualTo("userId", uid)
                .whereEqualTo("petId", petId)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    Map<String, String> notesMap = new HashMap<>();
                    for (QueryDocumentSnapshot doc : querySnapshot) {
                        notesMap.put(doc.getId(), doc.getString("description"));
                    }
                    callback.onNotesLoaded(notesMap);
                })
                .addOnFailureListener(callback::onError);
    }

    // ---------------------- CALLBACK INTERFACES ----------------------
    public interface NotesCallback {
        void onNotesLoaded(Map<String, String> notesMap);
        void onError(Exception e);
    }

    public interface NoteIdCallback {
        void onNoteAdded(String noteId);
        void onError(Exception e);
    }
}
