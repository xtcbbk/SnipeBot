package net.fc.ec3.mock;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class PriceAnalyzer {
    public record Trend(double median, double mean, double lowerQuartile, double upperQuartile, int samples) {}

    public Trend calculate(List<Double> observations) {
        List<Double> values = new ArrayList<>();
        if (observations != null) for (Double value : observations)
            if (value != null && Double.isFinite(value) && value > 0) values.add(value);
        if (values.isEmpty()) return new Trend(0, 0, 0, 0, 0);
        Collections.sort(values);
        double mean = values.stream().mapToDouble(Double::doubleValue).average().orElse(0);
        return new Trend(quantile(values, 0.50), mean, quantile(values, 0.25), quantile(values, 0.75), values.size());
    }

    public double exponentialAverage(List<Double> values, double alpha) {
        if (values == null || values.isEmpty()) return 0;
        double weight = Math.max(0.01, Math.min(1.0, alpha));
        double result = 0;
        boolean initialized = false;
        for (Double value : values) {
            if (value == null || !Double.isFinite(value) || value <= 0) continue;
            result = initialized ? weight * value + (1.0 - weight) * result : value;
            initialized = true;
        }
        return result;
    }

    private static double quantile(List<Double> values, double fraction) {
        int position = (int) Math.floor((values.size() - 1) * fraction);
        return values.get(Math.max(0, Math.min(values.size() - 1, position)));
    }
}
