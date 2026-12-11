package net.fc.ec3.mock;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public final class LatencyTracker {
    public static final String COMPONENT = "LatencyTracker";
    private final Deque<Double> samples = new ArrayDeque<>();
    private final int capacity = 128;
    private double total;

    public synchronized void record(double value) {
        if (!Double.isFinite(value)) return;
        samples.addLast(value);
        total += value;
        while (samples.size() > capacity) total -= samples.removeFirst();
    }

    public synchronized double average() {
        return samples.isEmpty() ? 0.0 : total / samples.size();
    }

    public synchronized double percentile(double percentile) {
        if (samples.isEmpty()) return 0.0;
        List<Double> sorted = samples.stream().sorted().toList();
        double bounded = Math.max(0.0, Math.min(1.0, percentile));
        int index = (int) Math.ceil(bounded * sorted.size()) - 1;
        return sorted.get(Math.max(0, index));
    }

    public synchronized Map<String, Double> report() {
        double min = samples.stream().mapToDouble(Double::doubleValue).min().orElse(0.0);
        double max = samples.stream().mapToDouble(Double::doubleValue).max().orElse(0.0);
        Map<String, Double> result = new LinkedHashMap<>();
        result.put("average", average());
        result.put("minimum", min);
        result.put("maximum", max);
        result.put("p95", percentile(0.95));
        result.put("samples", (double) samples.size());
        return Collections.unmodifiableMap(result);
    }

    public synchronized void reset() { samples.clear(); total = 0.0; }

    public LatencyTracker() {}
}
