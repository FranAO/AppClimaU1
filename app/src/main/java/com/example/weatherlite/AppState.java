package com.example.weatherlite;


public class AppState {
    private static AppState I;
    public String cityName;
    public double lat, lon;

    public static synchronized AppState get() {
        if (I == null) I = new AppState();
        return I;
    }

    public void setCity(String name, double lat, double lon) {
        this.cityName = name; this.lat = lat; this.lon = lon;
    }

    public boolean hasCity() { return cityName != null; }
}