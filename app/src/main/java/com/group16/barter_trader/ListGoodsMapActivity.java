package com.group16.barter_trader;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;

import com.google.android.gms.maps.CameraUpdate;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;
import com.group16.barter_trader.databinding.ActivityListGoodsMapBinding;

import java.util.ArrayList;
import java.util.List;

public class ListGoodsMapActivity extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private List<LatLng> goodsLocations = new ArrayList<>();

    private ActivityListGoodsMapBinding binding;

    private FirebaseDBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityListGoodsMapBinding.inflate(getLayoutInflater());
        dbHelper = new FirebaseDBHelper(getString(R.string.firebaseURL));
        setContentView(binding.getRoot());

        // Obtain the SupportMapFragment and get notified when the map is ready to be used.
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);

        Toolbar myToolbar = (Toolbar) findViewById(R.id.mapViewToolbar);
        setTitle("Map View");
        setSupportActionBar(myToolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            loadGoodsFromFirebase();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.list_goods_map_menu, menu);
        return true;
    }

    /**
     * Manipulates the map once available.
     * This callback is triggered when the map is ready to be used.
     * This is where we can add markers or lines, add listeners or move the camera. In this case,
     * we just add a marker near Sydney, Australia.
     * If Google Play services is not installed on the device, the user will be prompted to install
     * it inside the SupportMapFragment. This method will only be triggered once the user has
     * installed Google Play services and returned to the app.
     */
    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;

        for (LatLng location : goodsLocations) {
            mMap.addMarker(new MarkerOptions().position(location));
        }

        if (!goodsLocations.isEmpty()) {
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(goodsLocations.get(0), 10));
        }
        updateMapMarkers();
    }

    @Override
    public void onBackPressed() {
        Intent intent = new Intent(ListGoodsMapActivity.this, ReceiverActivity.class);
        startActivity(intent);
        finish();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            // Intent to navigate back to ListGoodsActivity
            Intent intent = new Intent(ListGoodsMapActivity.this, ListGoodsActivity.class);
            startActivity(intent);
            finish(); // Close the current activity
            return true;
        }
        return super.onOptionsItemSelected(item);
    }


    private void loadGoodsFromFirebase() {
        DatabaseReference goodsRef = dbHelper.getGoods();
        goodsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                goodsLocations.clear();
                for (DataSnapshot goodSnapshot: dataSnapshot.getChildren()) {
                    Good good = goodSnapshot.getValue(Good.class);
                    if (good != null && good.getLocation() != null) {
                        // Convert FirebaseLatLng to Google Maps LatLng
                        com.google.android.gms.maps.model.LatLng mapsLatLng =
                                new com.google.android.gms.maps.model.LatLng(
                                        good.getLocation().latitude,
                                        good.getLocation().longitude
                                );
                        goodsLocations.add(mapsLatLng);
                    }
                }
                updateMapMarkers();
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                // TODO: Handle possible errors.
            }
        });
    }


    private void updateMapMarkers() {
        if (mMap != null) {
            mMap.clear(); // Clear all markers

            // Create a builder for the bounds
            LatLngBounds.Builder builder = new LatLngBounds.Builder();

            // Add each marker location to the bounds
            for (LatLng location : goodsLocations) {
                mMap.addMarker(new MarkerOptions().position(location));
                builder.include(location);
            }

            if (!goodsLocations.isEmpty()) {
                // Build the bounds
                LatLngBounds bounds = builder.build();

                // Define a padding from the edges of the map in pixels
                int padding = 100; // This should be adjusted based on the screen size

                // Create a camera update with the bounds and padding
                CameraUpdate cu = CameraUpdateFactory.newLatLngBounds(bounds, padding);

                // Move the camera with the camera update
                mMap.animateCamera(cu);
            }
        }
    }
}