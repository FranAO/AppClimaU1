package com.example.weatherlite;

import java.util.List;

public class ForecastData {
    public final double current;
    public final List<Double> last24;
    public final double avg6;
    public final double trend;

    public ForecastData(double current, List<Double> last24, double avg6, double trend) {
        this.current = current; this.last24 = last24; this.avg6 = avg6; this.trend = trend;
    }
}