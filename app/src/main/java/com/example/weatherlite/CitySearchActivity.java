package com.example.weatherlite;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import org.json.JSONArray;
import org.json.JSONObject;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CitySearchActivity extends AppCompatActivity implements CityAdapter.OnCityClick {
    private ExecutorService exec;
    private Handler mainHandler;
    private CityAdapter adapter;
    private EditText etQuery;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_city_search);

        exec = Executors.newFixedThreadPool(2);
        mainHandler = new Handler(Looper.getMainLooper());

        RecyclerView rv = findViewById(R.id.rvCities);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CityAdapter(this);
        rv.setAdapter(adapter);

        etQuery = findViewById(R.id.etQuery);
        Button btnSearch = findViewById(R.id.btnDoSearch);

        btnSearch.setOnClickListener(v -> {
            String q = etQuery.getText().toString().trim();
            if (TextUtils.isEmpty(q)) { toast("Escribe una ciudad"); return; }
            searchCity(q);
        });
    }

    private void searchCity(String name) {
        exec.execute(() -> {
            try {
                String url = "https://geocoding-api.open-meteo.com/v1/search?name="
                        + URLEncoder.encode(name, "UTF-8") + "&count=10&language=es";
                String json = Net.get(url);
                JSONObject root = new JSONObject(json);
                JSONArray results = root.optJSONArray("results");
                List<CityItem> items = new ArrayList<>();
                if (results != null) {
                    for (int i = 0; i < results.length(); i++) {
                        JSONObject o = results.getJSONObject(i);
                        items.add(new CityItem(
                                o.optString("name", ""),
                                o.optString("country", ""),
                                o.getDouble("latitude"),
                                o.getDouble("longitude")));
                    }
                }
                mainHandler.post(() -> adapter.submit(items));
            } catch (Exception e) {
                mainHandler.post(() -> toast("Error: " + e.getMessage()));
            }
        });
    }

    @Override
    public void onCityClick(CityItem item) {
        AppState.get().setCity(item.name, item.lat, item.lon);
        CityDetailActivity.open(this, item.name, item.lat, item.lon);
    }

    private void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_SHORT).show(); }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        exec.shutdownNow();
    }
}