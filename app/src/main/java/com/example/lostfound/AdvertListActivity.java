package com.example.lostfound;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class AdvertListActivity extends AppCompatActivity {

    Button btnBack;
    EditText edtSearch;
    RecyclerView recyclerView;
    Spinner spinnerFilter;

    DatabaseHelper databaseHelper;
    AdvertAdapter advertAdapter;
    ArrayList<Advert> advertList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_advert_list);

        btnBack = findViewById(R.id.btnBack);
        edtSearch = findViewById(R.id.edtSearch);
        recyclerView = findViewById(R.id.recyclerView);
        spinnerFilter = findViewById(R.id.spinnerFilter);

        databaseHelper = new DatabaseHelper(this);

        btnBack.setOnClickListener(v -> finish());

        String[] categories = {"All", "Electronics", "Pets", "Wallets", "Documents", "Keys", "Others"};

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categories);

        spinnerFilter.setAdapter(spinnerAdapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        loadAdverts();

        spinnerFilter.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int position, long id) {
                loadAdverts();
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
            }
        });

        edtSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                loadAdverts();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void loadAdverts() {
        String selectedCategory = "All";

        if (spinnerFilter != null && spinnerFilter.getSelectedItem() != null) {
            selectedCategory = spinnerFilter.getSelectedItem().toString();
        }

        String searchText = edtSearch.getText().toString().trim();

        if (searchText.isEmpty()) {
            if (selectedCategory.equals("All")) {
                advertList = databaseHelper.getAllAdverts();
            } else {
                advertList = databaseHelper.getAdvertsByCategory(selectedCategory);
            }
        } else {
            advertList = databaseHelper.searchAdverts(selectedCategory, searchText);
        }

        advertAdapter = new AdvertAdapter(this, advertList);
        recyclerView.setAdapter(advertAdapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAdverts();
    }
}