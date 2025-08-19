package com.s92076568.library;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.List;

public class Home extends AppCompatActivity implements UserBookClickListener {

    BottomNavigationView bottomNavigationView;
    RecyclerView recyclerViewBooksUser;
    UserBookAdapter userBookAdapter;
    DatabaseHelper databaseHelper;
    List<Book> bookList;

    // Current user info (you should get this from login session)
    private String currentUserId = "user123"; // Replace with actual user ID from session

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize views
        bottomNavigationView = findViewById(R.id.bottomNavigationView);
        recyclerViewBooksUser = findViewById(R.id.recyclerViewBooksUser);

        // Initialize database helper
        databaseHelper = new DatabaseHelper(this);

        // Setup RecyclerView
        setupRecyclerView();

        // Load books from database
        loadBooks();

        // Setup bottom navigation
        setupBottomNavigation();
    }

    private void setupRecyclerView() {
        bookList = new ArrayList<>();
        userBookAdapter = new UserBookAdapter(this, bookList, this);
        recyclerViewBooksUser.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewBooksUser.setAdapter(userBookAdapter);
    }

    private void loadBooks() {
        try {
            List<Book> books = databaseHelper.getAllBooks();
            if (books != null && !books.isEmpty()) {
                bookList.clear();
                bookList.addAll(books);
                userBookAdapter.updateBookList(bookList);
                Toast.makeText(this, "Loaded " + books.size() + " books", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "No books available", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error loading books: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void setupBottomNavigation() {
        bottomNavigationView.setSelectedItemId(R.id.nav_home); // Set default selected

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                Toast.makeText(this, "Home selected", Toast.LENGTH_SHORT).show();
                return true;
            } else if (id == R.id.nav_cart) {
                startActivity(new Intent(this, Cart.class));
                return true;
            } else if (id == R.id.nav_map) {
                startActivity(new Intent(this, Map.class));
                return true;
            }
            return false;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh books when returning to this activity
        loadBooks();
    }

    // Implementation of UserBookClickListener
    @Override
    public void onBookClick(Book book) {
        // Navigate to BookDetailsActivity for viewing book details
        Intent intent = new Intent(this, BookDetailsActivity.class);
        intent.putExtra("book", book);
        startActivity(intent);
    }

    @Override
    public void onAddToCartClick(Book book, int position) {
        // Create cart item WITHOUT imageUri but pass empty string for imageUri param
        CartItem cartItem = new CartItem(
                book.getBookId(),
                book.getBookName(),
                book.getAuthor(),
                "",                // empty string for imageUri removed from UI
                currentUserId
        );

        // Add to cart and update quantity
        boolean success = databaseHelper.addBookToCart(cartItem);

        if (success) {
            // Update the book quantity in the list
            int currentQuantity = Integer.parseInt(book.getQuantity());
            book.setQuantity(String.valueOf(currentQuantity - 1));

            // Update the adapter
            userBookAdapter.notifyItemChanged(position);

            Toast.makeText(this, "\"" + book.getBookName() + "\" added to cart!", Toast.LENGTH_SHORT).show();

            // Refresh the entire list to ensure consistency
            loadBooks();
        } else {
            Toast.makeText(this, "Failed to add book to cart", Toast.LENGTH_SHORT).show();
        }
    }
}
