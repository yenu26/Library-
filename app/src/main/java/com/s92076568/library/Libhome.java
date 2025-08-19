package com.s92076568.library;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.List;

public class Libhome extends AppCompatActivity implements BookItemClickListener {

    BottomNavigationView bottomNavigationView;
    private RecyclerView recyclerViewBooks;
    private BookAdapter bookAdapter;
    private DatabaseHelper databaseHelper;
    private List<Book> bookList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_libhome);

        // Initialize DatabaseHelper
        databaseHelper = new DatabaseHelper(this);

        // Initialize RecyclerView
        recyclerViewBooks = findViewById(R.id.recyclerViewBooks);
        recyclerViewBooks.setLayoutManager(new LinearLayoutManager(this));

        // Load books from database
        loadBooks();

        // Setup adapter with books from database and click listener
        bookAdapter = new BookAdapter(this, bookList, this); // 'this' as third parameter
        recyclerViewBooks.setAdapter(bookAdapter);

        // Check if a new book was added
        Book newBook = (Book) getIntent().getSerializableExtra("book");
        if (newBook != null) {
            boolean inserted = databaseHelper.insertBook(newBook);
            if (inserted) {
                // Refresh the book list
                loadBooks();
                bookAdapter.updateBookList(bookList);
                Toast.makeText(this, "Book added successfully!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Failed to add book. Book ID might already exist.", Toast.LENGTH_SHORT).show();
            }
        }

        // Bottom Navigation Setup
        bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.nav_libhome);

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
                startActivity(new Intent(this, EditBookDetails.class));
                overridePendingTransition(0, 0);
                return true;

            } else if (id == R.id.nav_libhome) {
                // Already on home screen
                return true;
            }

            return false;
        });
    }

    // Load books from database
    private void loadBooks() {
        bookList = databaseHelper.getAllBooks();
    }

    // Implement BookItemClickListener methods
    @Override
    public void onBookClick(Book book) {
        // Navigate to book details activity
        Intent intent = new Intent(this, BookDetailsActivity.class);
        intent.putExtra("book", book);
        startActivity(intent);
    }

    @Override
    public void onEditClick(Book book, int position) {
        showEditBookDialog(book, position);
    }

    @Override
    public void onDeleteClick(Book book, int position) {
        showDeleteConfirmationDialog(book, position);
    }

    private void showEditBookDialog(Book book, int position) {
        // Create a custom dialog for editing
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_edit_book, null);

        // Initialize dialog views
        EditText editBookName = dialogView.findViewById(R.id.editBookName);
        EditText editAuthor = dialogView.findViewById(R.id.editAuthor);
        EditText editQuantity = dialogView.findViewById(R.id.editQuantity);

        // Pre-fill with current values
        editBookName.setText(book.getBookName());
        editAuthor.setText(book.getAuthor());
        editQuantity.setText(book.getQuantity());

        builder.setView(dialogView);
        builder.setTitle("Edit Book: " + book.getBookName());

        builder.setPositiveButton("Update", (dialog, which) -> {
            String newBookName = editBookName.getText().toString().trim();
            String newAuthor = editAuthor.getText().toString().trim();
            String newQuantity = editQuantity.getText().toString().trim();

            // Validate input
            if (newBookName.isEmpty()) {
                Toast.makeText(this, "Book name is required", Toast.LENGTH_SHORT).show();
                return;
            }

            if (newAuthor.isEmpty()) {
                Toast.makeText(this, "Author name is required", Toast.LENGTH_SHORT).show();
                return;
            }

            if (newQuantity.isEmpty()) {
                Toast.makeText(this, "Quantity is required", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                int quantity = Integer.parseInt(newQuantity);
                if (quantity < 0) {
                    Toast.makeText(this, "Quantity cannot be negative", Toast.LENGTH_SHORT).show();
                    return;
                }
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Please enter a valid quantity", Toast.LENGTH_SHORT).show();
                return;
            }

            // Create updated book WITHOUT imageUri
            Book updatedBook = new Book(
                    book.getBookId(),
                    newBookName,
                    newAuthor,
                    newQuantity
            );

            // Update in database
            boolean success = databaseHelper.updateBook(updatedBook);

            if (success) {
                // Update adapter
                bookAdapter.updateBook(position, updatedBook);
                Toast.makeText(this, "Book updated successfully!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Failed to update book", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());

        AlertDialog dialog = builder.create();
        dialog.show();
    }

    private void showDeleteConfirmationDialog(Book book, int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Delete Book");
        builder.setMessage("Are you sure you want to delete \"" + book.getBookName() + "\"?\n\nThis action cannot be undone.");
        builder.setIcon(android.R.drawable.ic_dialog_alert);

        builder.setPositiveButton("Delete", (dialog, which) -> {
            boolean success = databaseHelper.deleteBook(book.getBookId());

            if (success) {
                // Remove from adapter
                bookAdapter.removeBook(position);
                Toast.makeText(this, "Book deleted successfully!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Failed to delete book", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());

        AlertDialog dialog = builder.create();
        dialog.show();

        // Customize button colors after showing dialog
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(getResources().getColor(android.R.color.holo_red_dark));
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(getResources().getColor(android.R.color.holo_blue_dark));
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Ensure home is selected when returning to this activity
        bottomNavigationView.setSelectedItemId(R.id.nav_libhome);

        // Refresh the book list from database in case books were updated
        loadBooks();
        if (bookAdapter != null) {
            bookAdapter.updateBookList(bookList);
        }
    }
}
