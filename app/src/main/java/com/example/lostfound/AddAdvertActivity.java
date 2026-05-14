package com.example.lostfound;

import android.Manifest;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.gms.common.api.Status;
import com.google.android.gms.tasks.CancellationTokenSource;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.libraries.places.api.Places;
import com.google.android.libraries.places.api.model.Place;
import com.google.android.libraries.places.widget.Autocomplete;
import com.google.android.libraries.places.widget.AutocompleteActivity;
import com.google.android.libraries.places.widget.model.AutocompleteActivityMode;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AddAdvertActivity extends AppCompatActivity {

    RadioGroup radioGroupStatus;
    EditText edtName, edtPhone, edtDescription, edtDate, edtLocation;
    Spinner spinnerCategory;
    ImageView imgPreview;
    Button btnBack, btnChooseImage, btnCurrentLocation, btnSave;

    Uri selectedImageUri = null;
    DatabaseHelper databaseHelper;
    FusedLocationProviderClient fusedLocationClient;

    private double selectedLatitude = 0.0;
    private double selectedLongitude = 0.0;
    private boolean hasSelectedLocation = false;

    ActivityResultLauncher<String[]> imagePickerLauncher = registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
        if (uri != null) {
            selectedImageUri = uri;
            imgPreview.setImageURI(uri);
            btnChooseImage.setText("Reupload Image");

            try {
                getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
            } catch (Exception e) {
                Toast.makeText(this, "Image selected for current session", Toast.LENGTH_SHORT).show();
            }
        }
    });

    ActivityResultLauncher<Intent> placesAutocompleteLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
        if (result.getResultCode() == RESULT_OK && result.getData() != null) {
            Place place = Autocomplete.getPlaceFromIntent(result.getData());
            LatLng latLng = place.getLatLng();

            if (latLng == null) {
                Toast.makeText(this, "Selected place does not have coordinates", Toast.LENGTH_SHORT).show();
                return;
            }

            String address = place.getAddress();
            String name = place.getName();

            if (address != null && !address.trim().isEmpty()) {
                edtLocation.setText(address);
            } else if (name != null && !name.trim().isEmpty()) {
                edtLocation.setText(name);
            } else {
                edtLocation.setText(formatCoordinates(latLng.latitude, latLng.longitude));
            }

            selectedLatitude = latLng.latitude;
            selectedLongitude = latLng.longitude;
            hasSelectedLocation = true;

        } else if (result.getResultCode() == AutocompleteActivity.RESULT_ERROR && result.getData() != null) {

            Status status = Autocomplete.getStatusFromIntent(result.getData());
            String errorMessage = status.getStatusMessage() == null ? "Unable to select location" : status.getStatusMessage();

            Toast.makeText(this, errorMessage, Toast.LENGTH_SHORT).show();
        }
    });

    ActivityResultLauncher<String[]> locationPermissionLauncher = registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), permissions -> {
        Boolean fineGranted = permissions.get(Manifest.permission.ACCESS_FINE_LOCATION);
        Boolean coarseGranted = permissions.get(Manifest.permission.ACCESS_COARSE_LOCATION);

        if (Boolean.TRUE.equals(fineGranted) || Boolean.TRUE.equals(coarseGranted)) {
            pickCurrentLocation();
        } else {
            Toast.makeText(this, "Location permission is required to use current location", Toast.LENGTH_SHORT).show();
        }
    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_advert);

        databaseHelper = new DatabaseHelper(this);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        initialisePlacesIfPossible();

        btnBack = findViewById(R.id.btnBack);
        radioGroupStatus = findViewById(R.id.radioGroupStatus);
        edtName = findViewById(R.id.edtName);
        edtPhone = findViewById(R.id.edtPhone);
        edtDescription = findViewById(R.id.edtDescription);
        edtDate = findViewById(R.id.edtDate);
        edtLocation = findViewById(R.id.edtLocation);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        imgPreview = findViewById(R.id.imgPreview);
        btnChooseImage = findViewById(R.id.btnChooseImage);
        btnCurrentLocation = findViewById(R.id.btnCurrentLocation);
        btnSave = findViewById(R.id.btnSave);

        btnBack.setOnClickListener(v -> finish());

        String[] categories = {"Electronics", "Pets", "Wallets", "Documents", "Keys", "Others"};

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categories);
        spinnerCategory.setAdapter(adapter);

        edtDate.setFocusable(false);
        edtDate.setClickable(true);
        edtDate.setOnClickListener(v -> showDatePicker());

        edtLocation.setFocusable(false);
        edtLocation.setClickable(true);
        edtLocation.setOnClickListener(v -> openLocationAutocomplete());

        btnCurrentLocation.setOnClickListener(v -> requestCurrentLocation());
        btnChooseImage.setOnClickListener(v -> imagePickerLauncher.launch(new String[]{"image/*"}));
        btnSave.setOnClickListener(v -> saveAdvert());
    }

    private void initialisePlacesIfPossible() {
        String apiKey = getString(R.string.google_maps_key);

        if (!apiKey.equals(" ") && !Places.isInitialized()) {
            Places.initialize(getApplicationContext(), apiKey);
        }
    }

    private void openLocationAutocomplete() {
        if (!Places.isInitialized()) {
            Toast.makeText(this, "Google Maps API key not found", Toast.LENGTH_LONG).show();
            return;
        }

        List<Place.Field> fields = Arrays.asList(Place.Field.ID, Place.Field.NAME, Place.Field.ADDRESS, Place.Field.LAT_LNG);

        Intent intent = new Autocomplete.IntentBuilder(AutocompleteActivityMode.OVERLAY, fields).build(this);

        placesAutocompleteLauncher.launch(intent);
    }

    private void requestCurrentLocation() {
        boolean fineGranted = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;

        boolean coarseGranted = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;

        if (fineGranted || coarseGranted) {
            pickCurrentLocation();
        } else {
            locationPermissionLauncher.launch(new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION});
        }
    }

    private void pickCurrentLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        Toast.makeText(this, "Getting current location...", Toast.LENGTH_SHORT).show();

        CancellationTokenSource cancellationTokenSource = new CancellationTokenSource();

        fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cancellationTokenSource.getToken()).addOnSuccessListener(this, location -> {
            if (location != null) {
                setCurrentLocation(location);
            } else {
                getLastKnownLocation();
            }
        }).addOnFailureListener(e -> getLastKnownLocation());
    }

    private void getLastKnownLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
            if (location != null) {
                setCurrentLocation(location);
            } else {
                Toast.makeText(this, "Unable to get current location. Enable device's location.", Toast.LENGTH_LONG).show();
            }
        }).addOnFailureListener(e -> Toast.makeText(this, "Unable to get current location", Toast.LENGTH_SHORT).show());
    }

    private void setCurrentLocation(Location location) {
        selectedLatitude = location.getLatitude();
        selectedLongitude = location.getLongitude();
        hasSelectedLocation = true;

        String addressText = getAddressFromCoordinates(selectedLatitude, selectedLongitude);
        edtLocation.setText(addressText);

        Toast.makeText(this, "Current location selected", Toast.LENGTH_SHORT).show();
    }

    private String getAddressFromCoordinates(double latitude, double longitude) {
        Geocoder geocoder = new Geocoder(this, Locale.getDefault());

        try {
            List<Address> addresses = geocoder.getFromLocation(latitude, longitude, 1);

            if (addresses != null && !addresses.isEmpty() && addresses.get(0).getAddressLine(0) != null) {

                return addresses.get(0).getAddressLine(0);
            }

        } catch (IOException e) {
            Toast.makeText(this, "Something went wrong", Toast.LENGTH_SHORT).show();
        }

        return formatCoordinates(latitude, longitude);
    }

    private String formatCoordinates(double latitude, double longitude) {
        return String.format(Locale.getDefault(), "%.6f, %.6f", latitude, longitude);
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();

        DatePickerDialog datePickerDialog = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            String selectedDate = String.format(Locale.getDefault(), "%02d/%02d/%04d", dayOfMonth, month + 1, year);
            edtDate.setText(selectedDate);
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));

        datePickerDialog.show();
    }

    private void saveAdvert() {
        try {
            int selectedStatusId = radioGroupStatus.getCheckedRadioButtonId();

            if (selectedStatusId == -1) {
                Toast.makeText(this, "Please select Lost or Found", Toast.LENGTH_SHORT).show();
                return;
            }

            String status = selectedStatusId == R.id.radioLost ? "Lost" : "Found";
            String name = edtName.getText().toString().trim();
            String phone = edtPhone.getText().toString().trim();
            String description = edtDescription.getText().toString().trim();
            String date = edtDate.getText().toString().trim();
            String location = edtLocation.getText().toString().trim();
            String category = spinnerCategory.getSelectedItem().toString();

            if (name.isEmpty() || phone.isEmpty() || description.isEmpty() || date.isEmpty() || location.isEmpty()) {

                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!hasSelectedLocation) {
                Toast.makeText(this, "Please enter the location or get current location", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!isValidPhoneNumber(phone)) {
                return;
            }

            if (selectedImageUri == null) {
                Toast.makeText(this, "Please upload an image", Toast.LENGTH_SHORT).show();
                return;
            }

            String timestamp = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(new Date());

            boolean inserted = databaseHelper.insertAdvert(status, name, phone, description, category, date, location, selectedImageUri.toString(), timestamp, selectedLatitude, selectedLongitude);

            if (inserted) {
                Toast.makeText(this, "Advert saved successfully", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to save advert", Toast.LENGTH_SHORT).show();
            }

        } catch (Exception e) {
            Toast.makeText(this, "Something went wrong", Toast.LENGTH_SHORT).show();
        }
    }

    private boolean isValidPhoneNumber(String phone) {
        try {
            Long.parseLong(phone);

            if (phone.length() < 8 || phone.length() > 15) {
                edtPhone.setError("Phone number must be 8 to 15 digits");
                Toast.makeText(this, "Phone number must be 8 to 15 digits", Toast.LENGTH_SHORT).show();
                return false;
            }

            return true;

        } catch (NumberFormatException e) {
            edtPhone.setError("Phone number should contain digits only");
            Toast.makeText(this, "Phone number should contain digits only", Toast.LENGTH_SHORT).show();
            return false;
        }
    }
}