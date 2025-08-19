package com.s92076568.library;

import java.io.Serializable;
import java.util.Date;

public class CartItem implements Serializable {
    private String cartItemId;
    private String bookId;
    private String bookName;
    private String author;
    private String imageUri;
    private Date dateAdded;
    private String userId; // To track which user added the item

    public CartItem() {
        this.dateAdded = new Date();
    }

    public CartItem(String bookId, String bookName, String author, String imageUri, String userId) {
        this.bookId = bookId;
        this.bookName = bookName;
        this.author = author;
        this.imageUri = imageUri;
        this.userId = userId;
        this.dateAdded = new Date();
        this.cartItemId = generateCartItemId();
    }

    private String generateCartItemId() {
        return "CART_" + bookId + "_" + System.currentTimeMillis();
    }

    // Getters and Setters
    public String getCartItemId() { return cartItemId; }
    public void setCartItemId(String cartItemId) { this.cartItemId = cartItemId; }

    public String getBookId() { return bookId; }
    public void setBookId(String bookId) { this.bookId = bookId; }

    public String getBookName() { return bookName; }
    public void setBookName(String bookName) { this.bookName = bookName; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getImageUri() { return imageUri; }
    public void setImageUri(String imageUri) { this.imageUri = imageUri; }

    public Date getDateAdded() { return dateAdded; }
    public void setDateAdded(Date dateAdded) { this.dateAdded = dateAdded; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
}