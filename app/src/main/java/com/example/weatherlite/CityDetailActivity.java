package com.example.weatherlite;

import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.*;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.*;
import java.util.concurrent.*;

public class CityDetailActivity extends AppCompatActivity {
    private String cityName;
    private double lat, lon;

    private TextView tvHeader, tvNow, tvAvg, tvTrend;
    private MiniChartView chart;

    private ExecutorService exec;
    private Future<ForecastData> future;
    private Handler mainHandler;
    private CacheWorker cache; // HandlerThread para cache en disco

    public static void open(Context ctx, String name, double lat, double lon) {
        Intent i = new Intent(ctx, CityDetailActivity.class);
        i.putExtra("name", name);
        i.putExtra("lat", lat);
        i.putExtra("lon", lon);
        ctx.startActivity(i);
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_city_detail);

        cityName = getIntent().getStringExtra("name");
        lat = getIntent().getDoubleExtra("lat", 0);
        lon = getIntent().getDoubleExtra("lon", 0);

        exec = Executors.newFixedThreadPool(2);
        mainHandler = new Handler(Looper.getMainLooper());
        cache = new CacheWorker(this);

        tvHeader = findViewById(R.id.tvHeader);
        tvNow    = findViewById(R.id.tvNow);
        tvAvg    = findViewById(R.id.tvAvg);
        tvTrend  = findViewById(R.id.tvTrend);
        chart    = findViewById(R.id.chart);

        tvHeader.setText(cityName);
        tvHeader.setTypeface(Typeface.DEFAULT_BOLD);

        Button btnLoad   = findViewById(R.id.btnLoad);
        Button btnCancel = findViewById(R.id.btnCancel);

        btnLoad.setOnClickListener(v -> {
            startForecast();
            awaitForecast();
        });
        btnCancel.setOnClickListener(v -> cancelForecast());

        // Carga automática al entrar
        btnLoad.performClick();
    }

    private void startForecast() {
        future = exec.submit(new Callable<ForecastData>() {
            @Override public ForecastData call() throws Exception {
                String url = "https://api.open-meteo.com/v1/forecast?latitude=" + lat + "&longitude=" + lon +
                        "&hourly=temperature_2m,relative_humidity_2m&current_weather=true&timezone=auto";
                String raw = Net.get(url);
                cache.save("last_forecast.json", raw); // escribe en disco en hilo dedicado

                JSONObject r = new JSONObject(raw);
                double currentTemp = r.getJSONObject("current_weather").getDouble("temperature");

                JSONObject hourly = r.getJSONObject("hourly");
                JSONArray temps = hourly.getJSONArray("temperature_2m");

                List<Double> last24 = new ArrayList<>();
                for (int i = Math.max(0, temps.length() - 24); i < temps.length(); i++) {
                    last24.add(temps.getDouble(i));
                }

                // “Pronóstico local”: promedio últimas 6 y tendencia (última - penúltima)
                double avg6 = 0; int n=0;
                for (int i = temps.length() - 6; i < temps.length(); i++) if (i >= 0) { avg6 += temps.getDouble(i); n++; }
                double last = temps.getDouble(temps.length() - 1);
                double prev = temps.length() >= 2 ? temps.getDouble(temps.length() - 2) : last;
                double trend = last - prev;

                // Simula trabajo pesado
                for (int i=0;i<300;i++) {
                    if (Thread.currentThread().isInterrupted()) throw new InterruptedException();
                }
                return new ForecastData(currentTemp, last24, (n==0?last:avg6/n), trend);
            }
        });
    }

    private void awaitForecast() {
        exec.execute(() -> {
            try {
                ForecastData d = future.get(8, TimeUnit.SECONDS); // Future + timeout
                mainHandler.post(() -> {
                    showForecast(d);
                });
            } catch (TimeoutException te) {
                mainHandler.post(() -> toast("Tarda mucho (timeout). Puedes Cancelar."));
            } catch (InterruptedException | ExecutionException e) {
                mainHandler.post(() -> toast("Error: " + e.getMessage()));
            }
        });
    }

    private void showForecast(ForecastData d) {
        tvNow.setText(String.format(Locale.getDefault(), "Ahora: %.1f °C", d.current));
        tvAvg.setText(String.format(Locale.getDefault(), "Promedio (6h): %.1f °C", d.avg6));
        tvTrend.setText(String.format(Locale.getDefault(), "Tendencia: %+,.1f °C", d.trend));
        chart.setData(d.last24);
    }

    private void cancelForecast() {
        if (future != null && !future.isDone()) {
            boolean ok = future.cancel(true);
            toast(ok ? "Cancelado." : "No se pudo cancelar.");
        }
    }

    private void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_SHORT).show(); }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        exec.shutdownNow();
        cache.quit();
    }
}