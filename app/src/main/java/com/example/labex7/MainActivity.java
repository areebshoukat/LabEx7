package com.example.labex7;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.ListView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private ArrayList<Book> data = new ArrayList<>();
    private ArrayAdapter<Book> adapter;

    private ListView listView;
    private ImageButton fabAdd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main); // uses your ConstraintLayout with listViewBooks + fabAdd

        db = new DatabaseHelper(this);

        listView = findViewById(R.id.listViewBooks);
        fabAdd = findViewById(R.id.fabAdd);

        // Simple built-in row layout; shows Book.toString()
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, data);
        listView.setAdapter(adapter);

        // Add new book
        fabAdd.setOnClickListener(v -> {
            Intent i = new Intent(MainActivity.this, AddEditBookActivity.class);
            startActivity(i);
        });

        // Tap = edit
        listView.setOnItemClickListener((parent, view, position, id) -> {
            Book b = data.get(position);
            Intent i = new Intent(MainActivity.this, AddEditBookActivity.class);
            i.putExtra("BOOK_ID", b.id);
            startActivity(i);
        });

        // Long-press = delete
        listView.setOnItemLongClickListener((parent, view, position, id) -> {
            Book b = data.get(position);
            new AlertDialog.Builder(MainActivity.this)
                    .setTitle("Delete")
                    .setMessage("Delete \"" + b.title + "\"?")
                    .setPositiveButton("Delete", (DialogInterface dialog, int which) -> {
                        db.deleteBook(b.id);
                        loadData();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
            return true;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData(); // refresh list after add/edit
    }

    private void loadData() {
        data.clear();
        data.addAll(db.getAllBooks());
        adapter.notifyDataSetChanged();
    }
}
