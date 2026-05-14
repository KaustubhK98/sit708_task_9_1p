package com.example.lostfound;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    Button btnCreateAdvert, btnShowAdverts, btnShowMap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnCreateAdvert = findViewById(R.id.btnCreateAdvert);
        btnShowAdverts = findViewById(R.id.btnShowAdverts);
        btnShowMap = findViewById(R.id.btnShowMap);


        btnCreateAdvert.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, AddAdvertActivity.class)));

        btnShowAdverts.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, AdvertListActivity.class)));

        btnShowMap.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, MapActivity.class)));
    }
}