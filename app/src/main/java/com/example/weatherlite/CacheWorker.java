package com.example.weatherlite;

import android.content.Context;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import java.io.File;
import java.io.FileOutputStream;

public class CacheWorker {
    private final HandlerThread ht = new HandlerThread("CacheHT");
    private final Handler h;
    private final Context ctx;

    public CacheWorker(Context ctx) {
        this.ctx = ctx.getApplicationContext();
        ht.start();
        h = new Handler(ht.getLooper());
    }

    public void save(String fileName, String json) {
        h.post(() -> {
            try {
                File f = new File(ctx.getFilesDir(), fileName);
                try (FileOutputStream fos = new FileOutputStream(f)) {
                    fos.write(json.getBytes());
                }
            } catch (Exception ignored) {}
        });
    }

    public static void quickCompact(Context ctx) {
        // Ejemplo: no hace nada real, solo simula compactación
        HandlerThread t = new HandlerThread("CompactHT");
        t.start();
        Handler h = new Handler(t.getLooper());
        h.post(() -> {
            try { Thread.sleep(300); } catch (InterruptedException ignored) {}
            Looper.myLooper().quitSafely();
        });
    }

    public void quit() { ht.quitSafely(); }
}