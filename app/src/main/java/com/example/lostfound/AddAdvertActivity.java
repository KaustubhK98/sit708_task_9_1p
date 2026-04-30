package com.example.lostfound;

import android.app.DatePickerDialog;
import android.content.Intent;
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

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class AddAdvertActivity extends AppCompatActivity {

    RadioGroup radioGroupStatus;
    EditText edtName, edtPhone, edtDescription, edtDate, edtLocation;
    Spinner spinnerCategory;
    ImageView imgPreview;
    Button btnBack, btnChooseImage, btnSave;

    Uri selectedImageUri = null;
    DatabaseHelper databaseHelper;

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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_advert);

        databaseHelper = new DatabaseHelper(this);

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
        btnSave = findViewById(R.id.btnSave);

        btnBack.setOnClickListener(v -> finish());

        String[] categories = {"Electronics", "Pets", "Wallets", "Documents", "Keys", "Others"};

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categories);
        spinnerCategory.setAdapter(adapter);

        edtDate.setFocusable(false);
        edtDate.setClickable(true);
        edtDate.setOnClickListener(v -> showDatePicker());

        btnChooseImage.setOnClickListener(v -> imagePickerLauncher.launch(new String[]{"image/*"}));

        btnSave.setOnClickListener(v -> saveAdvert());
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

            if (!isValidPhoneNumber(phone)) {
                return;
            }

            if (selectedImageUri == null) {
                Toast.makeText(this, "Please upload an image", Toast.LENGTH_SHORT).show();
                return;
            }

            String timestamp = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(new Date());

            boolean inserted = databaseHelper.insertAdvert(status, name, phone, description, category, date, location, selectedImageUri.toString(), timestamp);

            if (inserted) {
                Toast.makeText(this, "Advert saved successfully", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to save advert", Toast.LENGTH_SHORT).show();
            }

        } catch (Exception e) {
            Toast.makeText(this, "Something went wrong while saving the advert", Toast.LENGTH_SHORT).show();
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