package com.s92076568.library;

public interface UserBookClickListener {
    void onBookClick(Book book); // View book details
    void onAddToCartClick(Book book, int position); // Add book to cart
}