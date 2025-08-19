package com.s92076568.library;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class BookAdapter extends RecyclerView.Adapter<BookAdapter.BookViewHolder> {

    private Context context;
    private List<Book> bookList;
    private BookItemClickListener listener;

    public BookAdapter(Context context, List<Book> bookList, BookItemClickListener listener) {
        this.context = context;
        this.bookList = bookList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public BookViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_book, parent, false);
        return new BookViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookViewHolder holder, int position) {
        Book book = bookList.get(position);

        // Set book details
        holder.textBookName.setText(book.getBookName());
        holder.textAuthor.setText("Author: " + book.getAuthor());
        holder.textQuantity.setText("Qty: " + book.getQuantity());
        holder.textBookId.setText("ID: " + book.getBookId());

        // Removed image handling

        // Set click listeners
        holder.layoutMainContent.setOnClickListener(v -> {
            if (listener != null) {
                listener.onBookClick(book);
            }
        });

        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEditClick(book, holder.getAdapterPosition());
            }
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteClick(book, holder.getAdapterPosition());
            }
        });
    }

    @Override
    public int getItemCount() {
        return bookList.size();
    }

    // Method to update the book list
    public void updateBookList(List<Book> newBookList) {
        this.bookList = newBookList;
        notifyDataSetChanged();
    }

    // Method to remove a book from the list
    public void removeBook(int position) {
        if (position >= 0 && position < bookList.size()) {
            bookList.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, bookList.size());
        }
    }

    // Method to update a specific book
    public void updateBook(int position, Book updatedBook) {
        if (position >= 0 && position < bookList.size()) {
            bookList.set(position, updatedBook);
            notifyItemChanged(position);
        }
    }

    public static class BookViewHolder extends RecyclerView.ViewHolder {
        // Removed ImageView imageBook;
        TextView textBookName, textAuthor, textQuantity, textBookId;
        Button btnEdit, btnDelete;
        LinearLayout layoutMainContent;

        public BookViewHolder(@NonNull View itemView) {
            super(itemView);

            // Removed imageBook = itemView.findViewById(R.id.imageBook);
            textBookName = itemView.findViewById(R.id.textBookName);
            textAuthor = itemView.findViewById(R.id.textAuthor);
            textQuantity = itemView.findViewById(R.id.textQuantity);
            textBookId = itemView.findViewById(R.id.textBookId);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            layoutMainContent = itemView.findViewById(R.id.layoutMainContent);
        }
    }
}
