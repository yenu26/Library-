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

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    private Context context;
    private List<CartItem> cartItems;
    private CartItemClickListener listener;

    public CartAdapter(Context context, List<CartItem> cartItems, CartItemClickListener listener) {
        this.context = context;
        this.cartItems = cartItems;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_cart, parent, false);
        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        CartItem cartItem = cartItems.get(position);

        // Set cart item details
        holder.textBookNameCart.setText(cartItem.getBookName());
        holder.textAuthorCart.setText("Author: " + cartItem.getAuthor());
        holder.textBookIdCart.setText("ID: " + cartItem.getBookId());

        // Format and set date added
        if (cartItem.getDateAdded() != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault());
            holder.textDateAdded.setText("Added: " + sdf.format(cartItem.getDateAdded()));
        } else {
            holder.textDateAdded.setText("Added: Recently");
        }

        // Set click listeners
        holder.layoutMainContent.setOnClickListener(v -> {
            if (listener != null) {
                listener.onCartItemClick(cartItem);
            }
        });

        holder.btnRemoveFromCart.setOnClickListener(v -> {
            if (listener != null) {
                listener.onRemoveFromCartClick(cartItem, holder.getAdapterPosition());
            }
        });
    }

    @Override
    public int getItemCount() {
        return cartItems.size();
    }

    // Method to update the cart list
    public void updateCartItems(List<CartItem> newCartItems) {
        this.cartItems = newCartItems;
        notifyDataSetChanged();
    }

    // Method to remove a cart item from the list
    public void removeCartItem(int position) {
        if (position >= 0 && position < cartItems.size()) {
            cartItems.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, cartItems.size());
        }
    }

    public static class CartViewHolder extends RecyclerView.ViewHolder {
        TextView textBookNameCart, textAuthorCart, textBookIdCart, textDateAdded;
        Button btnRemoveFromCart;
        LinearLayout layoutMainContent;

        public CartViewHolder(@NonNull View itemView) {
            super(itemView);

            // Initialize views
            textBookNameCart = itemView.findViewById(R.id.textBookNameCart);
            textAuthorCart = itemView.findViewById(R.id.textAuthorCart);
            textBookIdCart = itemView.findViewById(R.id.textBookIdCart);
            textDateAdded = itemView.findViewById(R.id.textDateAdded);
            btnRemoveFromCart = itemView.findViewById(R.id.btnRemoveFromCart);
            layoutMainContent = itemView.findViewById(R.id.layoutMainContent);
        }
    }
}
