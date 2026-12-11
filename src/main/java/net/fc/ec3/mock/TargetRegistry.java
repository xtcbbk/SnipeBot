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

public final class TargetRegistry {
    public static final String COMPONENT = "TargetRegistry";
    private final Map<String, Map<String, Object>> entries = new LinkedHashMap<>();
    private long generation;

    public synchronized int rebuild(Collection<Map<String, Object>> rows, String keyField) {
        entries.clear();
        if (rows != null) for (Map<String, Object> row : rows) {
            if (row == null) continue;
            Object raw = row.get(keyField);
            if (raw == null) continue;
            String key = raw.toString().trim().toLowerCase(Locale.ROOT);
            if (!key.isEmpty()) entries.put(key, Collections.unmodifiableMap(new LinkedHashMap<>(row)));
        }
        generation++;
        return entries.size();
    }

    public synchronized Optional<Map<String, Object>> find(String value) {
        if (value == null) return Optional.empty();
        return Optional.ofNullable(entries.get(value.trim().toLowerCase(Locale.ROOT)));
    }

    public synchronized List<Map<String, Object>> values() {
        return List.copyOf(entries.values());
    }

    public synchronized List<String> keysStartingWith(String prefix) {
        String normalized = prefix == null ? "" : prefix.toLowerCase(Locale.ROOT);
        return entries.keySet().stream().filter(k -> k.startsWith(normalized)).sorted().toList();
    }

    public synchronized Map<String, Object> statistics() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("size", entries.size());
        result.put("generation", generation);
        result.put("component", "TargetRegistry");
        result.put("keys", List.copyOf(entries.keySet()));
        return Collections.unmodifiableMap(result);
    }

    public TargetRegistry() {}
}
