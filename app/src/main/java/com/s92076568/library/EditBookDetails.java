package com.s92076568.library;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class EditBookDetails extends AppCompatActivity {

    private EditText editBookId, editBookName, editAuthor;
    private Spinner spinnerQuantity;
    private Button btnUpdate;
    private DatabaseHelper databaseHelper;
    BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_book_details);

        // Initialize DatabaseHelper
        databaseHelper = new DatabaseHelper(this);

        // Bottom navigation setup
        bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.nav_libeditbookdetails);

        // Clear and inflate librarian menu
        bottomNavigationView.getMenu().clear();
        bottomNavigationView.inflateMenu(R.menu.lib_bottom_nav_menu);

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_libmap) {
                startActivity(new Intent(this, LibMap.class));
                overridePendingTransition(0, 0);
                return true;

            } else if (id == R.id.nav_libeditbookdetails) {
                // Already on Edit Book screen
                return true;

            } else if (id == R.id.nav_libhome) {
                startActivity(new Intent(this, Libhome.class));
                overridePendingTransition(0, 0);
                return true;
            }

            return false;
        });

        // Initialize views
        editBookId = findViewById(R.id.editBookId);
        editBookName = findViewById(R.id.editBookName);
        editAuthor = findViewById(R.id.editAuthor);
        spinnerQuantity = findViewById(R.id.spinnerQuantity);
        btnUpdate = findViewById(R.id.btnUpdate);

        // Set quantity spinner
        String[] quantities = {"1", "2", "3", "4", "5", "6", "7", "8", "9", "10"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, quantities);
        spinnerQuantity.setAdapter(adapter);

        // Update Book button click
        btnUpdate.setOnClickListener(v -> {
            String bookId = editBookId.getText().toString().trim();
            String name = editBookName.getText().toString().trim();
            String author = editAuthor.getText().toString().trim();
            String quantity = spinnerQuantity.getSelectedItem().toString();

            if (bookId.isEmpty() || name.isEmpty() || author.isEmpty()) {
                Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show();
                return;
            }

            // Check if book ID already exists in database
            if (databaseHelper.checkBookExists(bookId)) {
                Toast.makeText(this, "Book ID already exists! Please use a different ID.", Toast.LENGTH_SHORT).show();
                return;
            }

            Book book = new Book(bookId, name, author, quantity);

            // Insert book into database
            boolean success = databaseHelper.insertBook(book);

            if (success) {
                Toast.makeText(this, "Book added successfully!", Toast.LENGTH_SHORT).show();
                clearFields();

                // Navigate back to LibHome
                Intent intent = new Intent(EditBookDetails.this, Libhome.class);
                startActivity(intent);
            } else {
                Toast.makeText(this, "Failed to add book. Please try again.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void clearFields() {
        editBookId.setText("");
        editBookName.setText("");
        editAuthor.setText("");
        spinnerQuantity.setSelection(0);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Ensure EditBookDetails is selected when returning to this activity
        bottomNavigationView.setSelectedItemId(R.id.nav_libeditbookdetails);
    }
}
