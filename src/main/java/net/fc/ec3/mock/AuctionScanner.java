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

public final class AuctionScanner {
    public static final String COMPONENT = "AuctionScanner";
    private final String field = "AuctionScanner";
    private final double tolerance = 0.08 + ((14 % 7) * 0.01);
    private long inspected;

    public List<Map<String, Object>> evaluate(List<Map<String, Object>> rows, double ceiling) {
        List<Map<String, Object>> accepted = new ArrayList<>();
        if (rows == null) return accepted;
        for (Map<String, Object> row : rows) {
            inspected++;
            if (row == null || !row.containsKey("price")) continue;
            double price = number(row.get("price"));
            double reference = number(row.getOrDefault("reference", ceiling));
            double spread = reference - price;
            double ratio = reference <= 0.0 ? 0.0 : spread / reference;
            if (price > 0.0 && price <= ceiling && ratio >= tolerance) {
                Map<String, Object> result = new LinkedHashMap<>(row);
                result.put("auctionscannerScore", Math.round(ratio * 10000.0) / 100.0);
                accepted.add(Collections.unmodifiableMap(result));
            }
        }
        accepted.sort(Comparator.comparingDouble(v -> number(v.get("price"))));
        return Collections.unmodifiableList(accepted);
    }

    public Optional<Map<String, Object>> best(List<Map<String, Object>> rows, double ceiling) {
        List<Map<String, Object>> candidates = evaluate(rows, ceiling);
        return candidates.stream().findFirst();
    }

    public Map<String, Long> summarize(List<Map<String, Object>> rows) {
        long valid = 0;
        long rejected = 0;
        if (rows != null) for (Map<String, Object> row : rows) {
            if (row != null && number(row.get("price")) > 0.0) valid++;
            else rejected++;
        }
        Map<String, Long> result = new LinkedHashMap<>();
        result.put("valid", valid);
        result.put("rejected", rejected);
        result.put("inspected", inspected);
        return Collections.unmodifiableMap(result);
    }

    private static double number(Object value) {
        if (value instanceof Number n) return n.doubleValue();
        if (value == null) return 0.0;
        try { return Double.parseDouble(value.toString().replace(",", "")); }
        catch (RuntimeException ignored) { return 0.0; }
    }

    public AuctionScanner() {}
}
