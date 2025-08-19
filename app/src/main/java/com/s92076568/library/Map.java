package com.s92076568.library;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class Map extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap myMap;
    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);

        // Initialize and set up the map
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        } else {
            Toast.makeText(this, "Map fragment not found", Toast.LENGTH_SHORT).show();
        }

        // Set up Bottom Navigation
        bottomNavigationView = findViewById(R.id.bottomNavigationView);
        setupBottomNavigation();

        // Set up Sign Out button
        Button signOutButton = findViewById(R.id.signOutButton);
        signOutButton.setOnClickListener(v -> {
            // Clear shared preferences (or any other session data)
            SharedPreferences preferences = getSharedPreferences("MyPrefs", MODE_PRIVATE);
            preferences.edit().clear().apply();

            // Redirect to SignIn screen
            Intent intent = new Intent(Map.this, SignIn.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }

    private void setupBottomNavigation() {
        bottomNavigationView.setSelectedItemId(R.id.nav_map);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                startActivity(new Intent(this, Home.class));
                return true;
            } else if (id == R.id.nav_cart) {
                startActivity(new Intent(this, Cart.class));
                return true;
            } else if (id == R.id.nav_map) {
                return true; // Already on map
            }
            return false;
        });
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        myMap = googleMap;

        // Set map type (NORMAL or HYBRID)
        myMap.setMapType(GoogleMap.MAP_TYPE_NORMAL);

        // Add a marker and move the camera
        LatLng myplace = new LatLng(6.220022244626859, 80.12066252564557);
        myMap.addMarker(new MarkerOptions().position(myplace).title("Ambalangoda Library"));
        myMap.moveCamera(CameraUpdateFactory.newLatLngZoom(myplace, 18.0f));

        // Enable zoom controls
        myMap.getUiSettings().setZoomControlsEnabled(true);

        // Confirm map loaded
        Toast.makeText(this, "Map is ready", Toast.LENGTH_SHORT).show();
    }
}
