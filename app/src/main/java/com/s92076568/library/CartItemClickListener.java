package com.s92076568.library;

public interface CartItemClickListener {
    void onCartItemClick(CartItem cartItem); // View book details from cart
    void onRemoveFromCartClick(CartItem cartItem, int position); // Remove item from cart
}
