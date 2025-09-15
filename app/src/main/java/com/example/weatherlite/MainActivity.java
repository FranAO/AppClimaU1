package com.example.weatherlite;


import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    Button btnSearch, btnLastCity, btnSettings;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnSearch   = findViewById(R.id.btnSearch);
        btnLastCity = findViewById(R.id.btnLastCity);
        btnSettings = findViewById(R.id.btnSettings);

        btnSearch.setOnClickListener(v ->
                startActivity(new Intent(this, CitySearchActivity.class)));

        btnLastCity.setOnClickListener(v -> {
            if (AppState.get().hasCity()) {
                Intent i = new Intent(this, CityDetailActivity.class);
                i.putExtra("name", AppState.get().cityName);
                i.putExtra("lat", AppState.get().lat);
                i.putExtra("lon", AppState.get().lon);
                startActivity(i);
            }
        });

        btnSettings.setOnClickListener(v ->
                startActivity(new Intent(this, SettingsActivity.class)));
    }
}