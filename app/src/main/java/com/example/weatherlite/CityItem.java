package com.example.weatherlite;

public class CityItem {
    public final String name, country;
    public final double lat, lon;
    public CityItem(String name, String country, double lat, double lon) {
        this.name = name; this.country = country; this.lat = lat; this.lon = lon;
    }
}