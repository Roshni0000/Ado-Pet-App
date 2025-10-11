package com.example.petadoption.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import com.example.petadoption.models.Note;
import java.util.ArrayList;
import java.util.List;

public class NotesDatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "pet_notes.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_NOTES = "notes";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_PET_ID = "pet_id";
    private static final String COLUMN_TEXT = "note_text";
    private static final String COLUMN_CREATED = "created_at";

    public NotesDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_TABLE = "CREATE TABLE " + TABLE_NOTES + "(" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                COLUMN_PET_ID + " INTEGER," +
                COLUMN_TEXT + " TEXT," +
                COLUMN_CREATED + " TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                ")";
        db.execSQL(CREATE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NOTES);
        onCreate(db);
    }

    public void addNote(int petId, String text) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_PET_ID, petId);
        values.put(COLUMN_TEXT, text);
        db.insert(TABLE_NOTES, null, values);
        db.close();
    }

    public List<Note> getNotesByPetId(int petId) {
        List<Note> notes = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_NOTES, null, COLUMN_PET_ID + "=?", new String[]{String.valueOf(petId)}, null, null, COLUMN_CREATED + " DESC");
        if (cursor.moveToFirst()) {
            do {
                Note note = new Note();
                note.id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
                note.petId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_PET_ID));
                note.text = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TEXT));
                note.createdAt = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CREATED));
                notes.add(note);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return notes;
    }

    public void updateNote(int noteId, String text) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TEXT, text);
        db.update(TABLE_NOTES, values, COLUMN_ID + "=?", new String[]{String.valueOf(noteId)});
        db.close();
    }

    public void deleteNote(int noteId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_NOTES, COLUMN_ID + "=?", new String[]{String.valueOf(noteId)});
        db.close();
    }
}
