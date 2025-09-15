package com.example.weatherlite;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;
import java.util.*;

public class MiniChartView extends View {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final List<Double> data = new ArrayList<>();
    private float anim = 1f; // 0..1

    public MiniChartView(Context c) { super(c); init(); }
    public MiniChartView(Context c, AttributeSet a) { super(c, a); init(); }
    private void init() { p.setStrokeWidth(4f); p.setStyle(Paint.Style.STROKE); }

    public void setData(List<Double> d) {
        data.clear();
        if (d != null) data.addAll(d);
        anim = 0f;
        // animacion simple
        post(new Runnable() {
            @Override public void run() {
                anim += 0.08f;
                if (anim < 1f) {
                    postDelayed(this, 16);
                } else { anim = 1f; }
                postInvalidateOnAnimation();
            }
        });
    }

    @Override
    protected void onDraw(Canvas c) {
        super.onDraw(c);
        if (data.size() < 2) return;
        float w = getWidth(), h = getHeight();
        double min = Collections.min(data), max = Collections.max(data);
        double range = Math.max(1e-6, max - min);
        float stepX = w / (Math.max(1, data.size()-1));

        float prevX = 0, prevY = map(data.get(0), min, range, h);
        for (int i = 1; i < (int)(data.size() * anim); i++) {
            float x = i * stepX;
            float y = map(data.get(i), min, range, h);
            c.drawLine(prevX, prevY, x, y, p);
            prevX = x; prevY = y;
        }
    }

    private float map(double v, double min, double range, float h) {
        // 0 arriba, h abajo -> invertimos para que mayor = más arriba
        double norm = (v - min) / range;
        return (float) (h - norm * h);
    }
}