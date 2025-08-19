package com.s92076568.library;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.GoogleApiAvailability;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class LibMap extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    BottomNavigationView bottomNavigationView;
    private static final String TAG = "LibMap";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lib_map);

        // Check if Google Play Services is available
        if (!isGooglePlayServicesAvailable()) {
            Toast.makeText(this, "Google Play Services not available", Toast.LENGTH_LONG).show();
            return;
        }

        // Bottom navigation setup
        bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.nav_libmap);

        // Clear and inflate librarian menu
        bottomNavigationView.getMenu().clear();
        bottomNavigationView.inflateMenu(R.menu.lib_bottom_nav_menu);

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_libmap) {
                return true;
            } else if (id == R.id.nav_libeditbookdetails) {
                startActivity(new Intent(this, EditBookDetails.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (id == R.id.nav_libhome) {
                startActivity(new Intent(this, Libhome.class));
                overridePendingTransition(0, 0);
                return true;
            }

            return false;
        });

        // Setup Sign Out Button
        Button signOutButton = findViewById(R.id.signOutButton);
        signOutButton.setOnClickListener(v -> {
            SharedPreferences preferences = getSharedPreferences("MyPrefs", MODE_PRIVATE);
            preferences.edit().clear().apply();

            Intent intent = new Intent(LibMap.this, SignIn.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        // Initialize map
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        if (mapFragment != null) {
            Log.d(TAG, "Map fragment found, getting map async");
            mapFragment.getMapAsync(this);
        } else {
            Log.e(TAG, "Map fragment is null!");
            Toast.makeText(this, "Error: Map fragment not found", Toast.LENGTH_LONG).show();
        }
    }

    private boolean isGooglePlayServicesAvailable() {
        GoogleApiAvailability googleApiAvailability = GoogleApiAvailability.getInstance();
        int status = googleApiAvailability.isGooglePlayServicesAvailable(this);
        if (status != ConnectionResult.SUCCESS) {
            if (googleApiAvailability.isUserResolvableError(status)) {
                googleApiAvailability.getErrorDialog(this, status, 2404).show();
            }
            return false;
        }
        return true;
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        Log.d(TAG, "onMapReady called");
        mMap = googleMap;

        if (mMap == null) {
            Log.e(TAG, "GoogleMap is null in onMapReady");
            Toast.makeText(this, "Error: Unable to initialize map", Toast.LENGTH_LONG).show();
            return;
        }

        try {
            LatLng ambalangodaLibrary = new LatLng(6.2358, 80.0533);
            mMap.addMarker(new MarkerOptions()
                    .position(ambalangodaLibrary)
                    .title("Ambalangoda Library")
                    .snippet("Public Library - Ambalangoda"));
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(ambalangodaLibrary, 16f));
            mMap.getUiSettings().setZoomControlsEnabled(true);

            Log.d(TAG, "Map setup completed successfully");
            Toast.makeText(this, "Map loaded successfully", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            Log.e(TAG, "Error setting up map: " + e.getMessage());
            Toast.makeText(this, "Error setting up map: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        bottomNavigationView.setSelectedItemId(R.id.nav_libmap);
    }
}
