package com.example.weatherlite;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.*;

public class CityAdapter extends RecyclerView.Adapter<CityAdapter.VH> {
    public interface OnCityClick { void onCityClick(CityItem item); }

    private final OnCityClick listener;
    private final List<CityItem> data = new ArrayList<>();

    public CityAdapter(OnCityClick l) { this.listener = l; }

    public void submit(List<CityItem> items) {
        data.clear(); data.addAll(items);
        notifyDataSetChanged();
    }

    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int vType) {
        View v = LayoutInflater.from(p.getContext()).inflate(R.layout.item_city, p, false);
        return new VH(v);
    }

    @Override public void onBindViewHolder(@NonNull VH h, int pos) {
        CityItem it = data.get(pos);
        h.tv.setText(it.name + " • " + it.country);
        h.itemView.setOnClickListener(v -> {
            // Runnable corto
            v.post(() -> listener.onCityClick(it));
        });
    }

    @Override public int getItemCount() { return data.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView tv; VH(View v){ super(v); tv = v.findViewById(R.id.tvCity); }
    }
}