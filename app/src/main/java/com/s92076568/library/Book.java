package com.s92076568.library;

import java.io.Serializable;

public class Book implements Serializable {
    private String bookId;
    private String bookName;
    private String author;
    private String quantity;

    public Book() {
        // Default constructor
    }

    public Book(String bookId, String bookName, String author, String quantity) {
        this.bookId = bookId;
        this.bookName = bookName;
        this.author = author;
        this.quantity = quantity;
    }

    // Getters
    public String getBookId() {
        return bookId;
    }

    public String getBookName() {
        return bookName;
    }

    public String getAuthor() {
        return author;
    }

    public String getQuantity() {
        return quantity;
    }

    // Setters
    public void setBookId(String bookId) {
        this.bookId = bookId;
    }

    public void setBookName(String bookName) {
        this.bookName = bookName;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public void setQuantity(String quantity) {
        this.quantity = quantity;
    }
}