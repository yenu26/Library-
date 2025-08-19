package com.s92076568.library;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;  // <-- Add this import
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class UserBookAdapter extends RecyclerView.Adapter<UserBookAdapter.UserBookViewHolder> {

    private Context context;
    private List<Book> bookList;
    private UserBookClickListener listener;

    public UserBookAdapter(Context context, List<Book> bookList, UserBookClickListener listener) {
        this.context = context;
        this.bookList = bookList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public UserBookViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_book_user, parent, false);
        return new UserBookViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserBookViewHolder holder, int position) {
        Book book = bookList.get(position);

        // Set book details
        holder.textBookName.setText(book.getBookName());
        holder.textAuthor.setText("Author: " + book.getAuthor());
        holder.textQuantity.setText("Available: " + book.getQuantity());
        holder.textBookId.setText("ID: " + book.getBookId());

        // Set click listener for viewing book details only
        holder.layoutMainContent.setOnClickListener(v -> {
            if (listener != null) {
                listener.onBookClick(book);
            }
        });

        // Set click listener for add to cart button
        holder.btnAddToCart.setOnClickListener(v -> {
            if (listener != null) {
                // Check if book is available
                int quantity = Integer.parseInt(book.getQuantity());
                if (quantity > 0) {
                    listener.onAddToCartClick(book, holder.getAdapterPosition());
                } else {
                    Toast.makeText(context, "Book not available", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Enable/disable add to cart button based on availability
        int quantity = Integer.parseInt(book.getQuantity());
        holder.btnAddToCart.setEnabled(quantity > 0);
        if (quantity <= 0) {
            holder.btnAddToCart.setText("Not Available");
            holder.btnAddToCart.setBackgroundColor(context.getResources().getColor(android.R.color.darker_gray));
        } else {
            holder.btnAddToCart.setText("Add to Cart");
            holder.btnAddToCart.setBackgroundColor(context.getResources().getColor(android.R.color.holo_green_dark));
        }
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

    public static class UserBookViewHolder extends RecyclerView.ViewHolder {
        ImageView imageBook;
        TextView textBookName, textAuthor, textQuantity, textBookId;
        Button btnAddToCart;
        LinearLayout layoutMainContent;

        public UserBookViewHolder(@NonNull View itemView) {
            super(itemView);

            // Initialize views (includes add to cart button)
            textBookName = itemView.findViewById(R.id.textBookName);
            textAuthor = itemView.findViewById(R.id.textAuthor);
            textQuantity = itemView.findViewById(R.id.textQuantity);
            textBookId = itemView.findViewById(R.id.textBookId);
            btnAddToCart = itemView.findViewById(R.id.btnAddToCart);
            layoutMainContent = itemView.findViewById(R.id.layoutMainContent);
        }
    }
}