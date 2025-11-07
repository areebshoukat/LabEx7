package com.example.labex7;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "library.db";
    private static final int DATABASE_VERSION = 1;

    // Table + columns
    private static final String TABLE_BOOKS = "books";
    private static final String COL_ID = "id";
    private static final String COL_TITLE = "title";
    private static final String COL_AUTHOR = "author";
    private static final String COL_GENRE = "genre";
    private static final String COL_YEAR = "year";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_BOOKS_TABLE = "CREATE TABLE " + TABLE_BOOKS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                COL_TITLE + " TEXT," +
                COL_AUTHOR + " TEXT," +
                COL_GENRE + " TEXT," +
                COL_YEAR + " INTEGER)";
        db.execSQL(CREATE_BOOKS_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BOOKS);
        onCreate(db);
    }

    // CREATE
    public boolean addBook(String title, String author, String genre, int year) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_TITLE, title);
        cv.put(COL_AUTHOR, author);
        cv.put(COL_GENRE, genre);
        cv.put(COL_YEAR, year);
        long result = db.insert(TABLE_BOOKS, null, cv);
        return result != -1;
    }

    // READ all (newest first)
    public ArrayList<Book> getAllBooks() {
        ArrayList<Book> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_BOOKS + " ORDER BY " + COL_ID + " DESC", null);
        try {
            int idIdx = cursor.getColumnIndexOrThrow(COL_ID);
            int tIdx = cursor.getColumnIndexOrThrow(COL_TITLE);
            int aIdx = cursor.getColumnIndexOrThrow(COL_AUTHOR);
            int gIdx = cursor.getColumnIndexOrThrow(COL_GENRE);
            int yIdx = cursor.getColumnIndexOrThrow(COL_YEAR);

            while (cursor.moveToNext()) {
                list.add(new Book(
                        cursor.getInt(idIdx),
                        cursor.getString(tIdx),
                        cursor.getString(aIdx),
                        cursor.getString(gIdx),
                        cursor.getInt(yIdx)
                ));
            }
        } finally {
            cursor.close();
        }
        return list;
    }

    // READ one (for edit)
    public Book getBookById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM " + TABLE_BOOKS + " WHERE " + COL_ID + "=?",
                new String[]{String.valueOf(id)});
        try {
            if (c.moveToFirst()) {
                int idIdx = c.getColumnIndexOrThrow(COL_ID);
                int tIdx = c.getColumnIndexOrThrow(COL_TITLE);
                int aIdx = c.getColumnIndexOrThrow(COL_AUTHOR);
                int gIdx = c.getColumnIndexOrThrow(COL_GENRE);
                int yIdx = c.getColumnIndexOrThrow(COL_YEAR);

                return new Book(
                        c.getInt(idIdx),
                        c.getString(tIdx),
                        c.getString(aIdx),
                        c.getString(gIdx),
                        c.getInt(yIdx)
                );
            }
        } finally {
            c.close();
        }
        return null;
    }

    // UPDATE
    public boolean updateBook(int id, String title, String author, String genre, int year) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_TITLE, title);
        cv.put(COL_AUTHOR, author);
        cv.put(COL_GENRE, genre);
        cv.put(COL_YEAR, year);
        int rows = db.update(TABLE_BOOKS, cv, COL_ID + "=?", new String[]{String.valueOf(id)});
        return rows > 0;
    }

    // DELETE
    public boolean deleteBook(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_BOOKS, COL_ID + "=?", new String[]{String.valueOf(id)});
        return rows > 0;
    }
}

