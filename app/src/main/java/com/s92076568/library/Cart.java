package com.s92076568.library;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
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

public class Cart extends AppCompatActivity implements CartItemClickListener {

    private BottomNavigationView bottomNavigationView;
    private RecyclerView recyclerViewCart;
    private TextView textCartHeader, textCartCount;
    private LinearLayout layoutEmptyCart;

    private CartAdapter cartAdapter;
    private DatabaseHelper databaseHelper;
    private List<CartItem> cartItems;

    private String currentUserId = "user123"; // Replace with actual user ID

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_cart);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initializeViews();
        databaseHelper = new DatabaseHelper(this);
        setupRecyclerView();
        loadCartItems();
        setupBottomNavigation();
    }

    private void initializeViews() {
        bottomNavigationView = findViewById(R.id.bottomNavigationView);
        recyclerViewCart = findViewById(R.id.recyclerViewCart);
        textCartHeader = findViewById(R.id.textCartHeader);
        textCartCount = findViewById(R.id.textCartCount);
        layoutEmptyCart = findViewById(R.id.layoutEmptyCart);
    }

    private void setupRecyclerView() {
        cartItems = new ArrayList<>();
        cartAdapter = new CartAdapter(this, cartItems, this);
        recyclerViewCart.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewCart.setAdapter(cartAdapter);
    }

    private void loadCartItems() {
        try {
            List<CartItem> items = databaseHelper.getCartItems(currentUserId);
            if (items != null && !items.isEmpty()) {
                cartItems.clear();
                cartItems.addAll(items);
                cartAdapter.updateCartItems(cartItems);
                updateCartUI(false);
                updateCartCount(items.size());
            } else {
                updateCartUI(true);
                updateCartCount(0);
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error loading cart: " + e.getMessage(), Toast.LENGTH_LONG).show();
            updateCartUI(true);
            updateCartCount(0);
        }
    }

    private void updateCartUI(boolean isEmpty) {
        if (isEmpty) {
            layoutEmptyCart.setVisibility(View.VISIBLE);
            recyclerViewCart.setVisibility(View.GONE);
        } else {
            layoutEmptyCart.setVisibility(View.GONE);
            recyclerViewCart.setVisibility(View.VISIBLE);
        }
    }

    private void updateCartCount(int count) {
        if (count == 0) {
            textCartCount.setText("Cart is empty");
        } else if (count == 1) {
            textCartCount.setText("1 item in cart");
        } else {
            textCartCount.setText(count + " items in cart");
        }
    }

    private void setupBottomNavigation() {
        bottomNavigationView.setSelectedItemId(R.id.nav_cart);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_cart) {
                return true;
            } else if (id == R.id.nav_home) {
                startActivity(new Intent(this, Home.class));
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
        loadCartItems();
    }

    @Override
    public void onCartItemClick(CartItem cartItem) {
        Book book = databaseHelper.getBookById(cartItem.getBookId());
        if (book != null) {
            Intent intent = new Intent(this, BookDetailsActivity.class);
            intent.putExtra("book", book);
            startActivity(intent);
        } else {
            Toast.makeText(this, "Book details not found", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRemoveFromCartClick(CartItem cartItem, int position) {
        boolean success = databaseHelper.removeFromCart(cartItem.getCartItemId());
        if (success) {
            cartAdapter.removeCartItem(position);
            int newCount = cartItems.size();
            updateCartCount(newCount);
            if (newCount == 0) updateCartUI(true);
            Toast.makeText(this, "\"" + cartItem.getBookName() + "\" removed from cart", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Failed to remove item from cart", Toast.LENGTH_SHORT).show();
        }
    }
}
