package com.s92076568.library;

public interface BookItemClickListener {
    void onBookClick(Book book);
    void onEditClick(Book book, int position);
    void onDeleteClick(Book book, int position);
}