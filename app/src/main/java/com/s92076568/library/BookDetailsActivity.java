package com.s92076568.library;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class BookDetailsActivity extends AppCompatActivity {

    private TextView textBookIdDetail, textBookNameDetail, textAuthorDetail, textQuantityDetail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_book_details);

        // Initialize views (ImageView removed)
        textBookIdDetail = findViewById(R.id.textBookIdDetail);
        textBookNameDetail = findViewById(R.id.textBookNameDetail);
        textAuthorDetail = findViewById(R.id.textAuthorDetail);
        textQuantityDetail = findViewById(R.id.textQuantityDetail);

        // Get book data from intent
        Book book = (Book) getIntent().getSerializableExtra("book");

        if (book != null) {
            displayBookDetails(book);
        }
    }

    private void displayBookDetails(Book book) {
        textBookIdDetail.setText("Book ID: " + book.getBookId());
        textBookNameDetail.setText(book.getBookName());
        textAuthorDetail.setText("Author: " + book.getAuthor());
        textQuantityDetail.setText("Available Quantity: " + book.getQuantity());
    }
}
