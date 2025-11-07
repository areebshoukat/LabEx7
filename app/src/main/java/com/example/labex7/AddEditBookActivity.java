package com.example.labex7;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AddEditBookActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private Integer editingId = null;

    private EditText etTitle, etAuthor, etGenre, etYear;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_book);

        // init
        db = new DatabaseHelper(this);
        etTitle = findViewById(R.id.etTitle);
        etAuthor = findViewById(R.id.etAuthor);
        etGenre = findViewById(R.id.etGenre);
        etYear  = findViewById(R.id.etYear);
        Button btnSave = findViewById(R.id.btnSave);

        // check if we're editing
        int maybeId = getIntent().getIntExtra("BOOK_ID", -1);
        if (maybeId != -1) {
            editingId = maybeId;
            setTitle("Edit Book");
            Book b = db.getBookById(editingId);
            if (b != null) {
                etTitle.setText(b.title);
                etAuthor.setText(b.author);
                etGenre.setText(b.genre);
                etYear.setText(String.valueOf(b.year));
            }
        } else {
            setTitle("Add Book");
        }

        // save button
        btnSave.setOnClickListener(v -> {
            String title = etTitle.getText().toString().trim();
            String author = etAuthor.getText().toString().trim();
            String genre = etGenre.getText().toString().trim();
            String yearStr = etYear.getText().toString().trim();

            if (title.isEmpty() || author.isEmpty() || yearStr.isEmpty()) {
                Toast.makeText(this, "Title, Author, and Year are required", Toast.LENGTH_SHORT).show();
                return;
            }

            int year = 0;
            try { year = Integer.parseInt(yearStr); } catch (Exception ignored) {}

            if (editingId == null) {
                // create
                boolean ok = db.addBook(title, author, genre, year);
                Toast.makeText(this, ok ? "Book added" : "Add failed", Toast.LENGTH_SHORT).show();
            } else {
                // update
                boolean ok = db.updateBook(editingId, title, author, genre, year);
                Toast.makeText(this, ok ? "Book updated" : "Update failed", Toast.LENGTH_SHORT).show();
            }

            finish(); // go back to MainActivity (which refreshes in onResume)
        });
    }
}
