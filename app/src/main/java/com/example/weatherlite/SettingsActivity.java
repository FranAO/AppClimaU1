package com.example.weatherlite;

import android.os.Bundle;
import android.widget.Button;
import com.google.android.material.materialswitch.MaterialSwitch;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.concurrent.*;

public class SettingsActivity extends AppCompatActivity {
    private ScheduledExecutorService scheduler;
    private MaterialSwitch swAuto;
    private TextView tvInfo;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_settings);

        swAuto = findViewById(R.id.swAuto);
        tvInfo = findViewById(R.id.tvInfo);
        Button btnCompact = findViewById(R.id.btnCompact);

        swAuto.setOnCheckedChangeListener((c, on) -> toggleAuto(on));
        btnCompact.setOnClickListener(v -> {
            CacheWorker.quickCompact(this);
            tvInfo.setText("Cache compactada.");
        });
    }

    private void toggleAuto(boolean on) {
        if (!AppState.get().hasCity()) {
            tvInfo.setText("Elige una ciudad primero en Búsqueda.");
            swAuto.setChecked(false);
            return;
        }
        if (on) {
            if (scheduler == null || scheduler.isShutdown())
                scheduler = Executors.newSingleThreadScheduledExecutor();
            tvInfo.setText("Autorefresco cada 15 min ON");
            scheduler.scheduleAtFixedRate(() -> {
                CityDetailActivity.open(this, AppState.get().cityName,
                        AppState.get().lat, AppState.get().lon);
            }, 0, 15, TimeUnit.MINUTES);
        } else {
            tvInfo.setText("Autorefresco OFF");
            if (scheduler != null) scheduler.shutdownNow();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (scheduler != null) scheduler.shutdownNow();
    }
}