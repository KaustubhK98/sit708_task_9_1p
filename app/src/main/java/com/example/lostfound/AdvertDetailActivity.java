package com.example.lostfound;

import android.app.AlertDialog;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AdvertDetailActivity extends AppCompatActivity {

    ImageView imgDetail;
    TextView txtStatus, txtCategory, txtName, txtPhone, txtDescription;
    TextView txtDate, txtLocation, txtTimestamp;
    Button btnBack, btnRemove;

    DatabaseHelper databaseHelper;
    int advertId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_advert_detail);

        databaseHelper = new DatabaseHelper(this);

        btnBack = findViewById(R.id.btnBack);
        imgDetail = findViewById(R.id.imgDetail);
        txtStatus = findViewById(R.id.txtStatus);
        txtCategory = findViewById(R.id.txtCategory);
        txtName = findViewById(R.id.txtName);
        txtPhone = findViewById(R.id.txtPhone);
        txtDescription = findViewById(R.id.txtDescription);
        txtDate = findViewById(R.id.txtDate);
        txtLocation = findViewById(R.id.txtLocation);
        txtTimestamp = findViewById(R.id.txtTimestamp);
        btnRemove = findViewById(R.id.btnRemove);

        btnBack.setOnClickListener(v -> finish());

        advertId = getIntent().getIntExtra("advertId", -1);

        if (advertId != -1) {
            loadAdvertDetails();
        } else {
            Toast.makeText(this, "Invalid advert selected", Toast.LENGTH_SHORT).show();
            finish();
        }

        btnRemove.setOnClickListener(v -> showRemoveConfirmationDialog());
    }

    private void loadAdvertDetails() {
        Advert advert = databaseHelper.getAdvertById(advertId);

        if (advert == null) {
            Toast.makeText(this, "Advert not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        txtStatus.setText("Status: " + advert.getStatus());
        txtCategory.setText("Category: " + advert.getCategory());
        txtName.setText("Name: " + advert.getName());
        txtPhone.setText("Phone: " + advert.getPhone());
        txtDescription.setText("Description: " + advert.getDescription());
        txtDate.setText("Date Lost/Found: " + advert.getDate());

        String locationText = "Location: " + advert.getLocation();
        if (advert.hasValidCoordinates()) {
            locationText += "\nCoordinates: " + advert.getLatitude() + ", " + advert.getLongitude();
        }
        txtLocation.setText(locationText);

        txtTimestamp.setText("Posted: " + advert.getTimestamp());

        if (advert.getImageUri() != null && !advert.getImageUri().isEmpty()) {
            try {
                imgDetail.setImageURI(Uri.parse(advert.getImageUri()));
            } catch (Exception e) {
                Toast.makeText(this, "Unable to load image", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void showRemoveConfirmationDialog() {
        new AlertDialog.Builder(this).setTitle("Remove Advert").setMessage("Has this item been returned to its owner? This will remove the advert from the list.").setPositiveButton("Yes, Remove", (dialog, which) -> removeAdvert()).setNegativeButton("Cancel", null).show();
    }

    private void removeAdvert() {
        boolean deleted = databaseHelper.deleteAdvert(advertId);

        if (deleted) {
            Toast.makeText(this, "Advert removed successfully", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Failed to remove advert", Toast.LENGTH_SHORT).show();
        }
    }
}