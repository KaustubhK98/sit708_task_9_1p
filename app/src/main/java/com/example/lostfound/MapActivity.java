package com.example.lostfound;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.gms.tasks.CancellationTokenSource;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.CircleOptions;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;

import java.util.ArrayList;
import java.util.Locale;

public class MapActivity extends AppCompatActivity implements OnMapReadyCallback {

    private static final double DEFAULT_RADIUS_KM = 100.0;

    private GoogleMap googleMap;
    private FusedLocationProviderClient fusedLocationClient;
    private DatabaseHelper databaseHelper;
    private Location userLocation;

    private Button btnBack, btnApplyRadius;
    private EditText edtRadiusKm;
    private TextView txtMapInfo;

    private final ActivityResultLauncher<String[]> locationPermissionLauncher = registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), permissions -> {
        Boolean fineGranted = permissions.get(Manifest.permission.ACCESS_FINE_LOCATION);
        Boolean coarseGranted = permissions.get(Manifest.permission.ACCESS_COARSE_LOCATION);

        if (Boolean.TRUE.equals(fineGranted) || Boolean.TRUE.equals(coarseGranted)) {
            loadUserLocation();
        } else {
            Toast.makeText(this, "Location permission is required", Toast.LENGTH_LONG).show();
            txtMapInfo.setText("Location permission denied");
        }
    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);

        databaseHelper = new DatabaseHelper(this);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        btnBack = findViewById(R.id.btnBack);
        btnApplyRadius = findViewById(R.id.btnApplyRadius);
        edtRadiusKm = findViewById(R.id.edtRadiusKm);
        txtMapInfo = findViewById(R.id.txtMapInfo);

        edtRadiusKm.setText(String.valueOf((int) DEFAULT_RADIUS_KM));

        btnBack.setOnClickListener(v -> finish());
        btnApplyRadius.setOnClickListener(v -> showNearbyAdvertsOnMap());

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.mapFragment);

        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    @Override
    public void onMapReady(@NonNull GoogleMap map) {
        googleMap = map;

        googleMap.getUiSettings().setZoomControlsEnabled(true);
        googleMap.getUiSettings().setMyLocationButtonEnabled(true);

        googleMap.setOnInfoWindowClickListener(marker -> {
            Object tag = marker.getTag();

            if (tag instanceof Integer) {
                Intent intent = new Intent(MapActivity.this, AdvertDetailActivity.class);
                intent.putExtra("advertId", (Integer) tag);
                startActivity(intent);
            }
        });

        requestLocationPermissionIfNeeded();
    }

    private void requestLocationPermissionIfNeeded() {
        boolean fineGranted = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;

        boolean coarseGranted = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;

        if (fineGranted || coarseGranted) {
            loadUserLocation();
        } else {
            locationPermissionLauncher.launch(new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION});
        }
    }

    private void loadUserLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        if (googleMap != null) {
            googleMap.setMyLocationEnabled(true);
        }

        txtMapInfo.setText("Getting your current location...");

        CancellationTokenSource cancellationTokenSource = new CancellationTokenSource();

        fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cancellationTokenSource.getToken()).addOnSuccessListener(this, location -> {
            if (location != null) {
                userLocation = location;
                showNearbyAdvertsOnMap();
            } else {
                loadLastKnownLocation();
            }
        }).addOnFailureListener(e -> loadLastKnownLocation());
    }

    private void loadLastKnownLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
            if (location != null) {
                userLocation = location;
                showNearbyAdvertsOnMap();
            } else {
                txtMapInfo.setText("Unable to get current location. Enable device location and try again.");
                Toast.makeText(this, "Unable to get current location", Toast.LENGTH_SHORT).show();
            }
        }).addOnFailureListener(e -> {
            txtMapInfo.setText("Unable to get current location. Please try again.");
            Toast.makeText(this, "Unable to get current location", Toast.LENGTH_SHORT).show();
        });
    }

    private void showNearbyAdvertsOnMap() {
        if (googleMap == null) {
            return;
        }

        if (userLocation == null) {
            txtMapInfo.setText("Waiting for your current location...");
            requestLocationPermissionIfNeeded();
            return;
        }

        double radiusKm = getRadiusKmFromInput();
        LatLng userLatLng = new LatLng(userLocation.getLatitude(), userLocation.getLongitude());

        googleMap.clear();

        googleMap.addMarker(new MarkerOptions().position(userLatLng).title("You are here").icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)));

        googleMap.addCircle(new CircleOptions().center(userLatLng).radius(radiusKm * 1000).strokeWidth(3));

        ArrayList<Advert> adverts = databaseHelper.getAllAdverts();

        int shownCount = 0;
        int skippedWithoutCoordinates = 0;

        for (Advert advert : adverts) {
            if (!advert.hasValidCoordinates()) {
                skippedWithoutCoordinates++;
                continue;
            }

            double distanceKm = calculateDistanceInKm(userLocation.getLatitude(), userLocation.getLongitude(), advert.getLatitude(), advert.getLongitude());

            if (distanceKm <= radiusKm) {
                LatLng advertLatLng = new LatLng(advert.getLatitude(), advert.getLongitude());

                Marker marker = googleMap.addMarker(new MarkerOptions().position(advertLatLng).title(advert.getStatus() + ": " + advert.getCategory()).snippet(advert.getLocation() + " • " + String.format(Locale.getDefault(), "%.2f km away", distanceKm)));

                if (marker != null) {
                    marker.setTag(advert.getId());
                }

                shownCount++;
            }
        }

        googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(userLatLng, getZoomForRadius(radiusKm)));

        String message = "Showing " + shownCount + " item(s) within " + String.format(Locale.getDefault(), "%.1f", radiusKm) + " km";

        txtMapInfo.setText(message);
    }

    private double getRadiusKmFromInput() {
        String radiusText = edtRadiusKm.getText().toString().trim();

        if (radiusText.isEmpty()) {
            edtRadiusKm.setText(String.valueOf((int) DEFAULT_RADIUS_KM));
            return DEFAULT_RADIUS_KM;
        }

        try {
            double radius = Double.parseDouble(radiusText);

            if (radius <= 0) {
                Toast.makeText(this, "Radius must be greater than 0 km", Toast.LENGTH_SHORT).show();
                edtRadiusKm.setText(String.valueOf((int) DEFAULT_RADIUS_KM));
                return DEFAULT_RADIUS_KM;
            }

            return radius;

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Enter a valid radius in km", Toast.LENGTH_SHORT).show();
            edtRadiusKm.setText(String.valueOf((int) DEFAULT_RADIUS_KM));
            return DEFAULT_RADIUS_KM;
        }
    }

    private double calculateDistanceInKm(double startLatitude, double startLongitude, double endLatitude, double endLongitude) {
        float[] result = new float[1];

        Location.distanceBetween(startLatitude, startLongitude, endLatitude, endLongitude, result);

        return result[0] / 1000.0;
    }

    private float getZoomForRadius(double radiusKm) {
        if (radiusKm <= 1) {
            return 15f;
        } else if (radiusKm <= 5) {
            return 13f;
        } else if (radiusKm <= 10) {
            return 12f;
        } else if (radiusKm <= 25) {
            return 10f;
        } else if (radiusKm <= 50) {
            return 9f;
        }

        return 8f;
    }
}