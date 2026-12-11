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

public final class AuctionSnapshot {
    public static final String COMPONENT = "AuctionSnapshot";
    private final Map<String, Object> attributes = new LinkedHashMap<>();
    private long revision;

    public synchronized AuctionSnapshot put(String key, Object value) {
        if (key == null || key.isBlank()) throw new IllegalArgumentException("key");
        if (value == null) attributes.remove(key.trim());
        else attributes.put(key.trim(), freeze(value));
        revision++;
        return this;
    }

    public synchronized Optional<Object> get(String key) {
        return Optional.ofNullable(attributes.get(key));
    }

    public synchronized String text(String key, String fallback) {
        Object value = attributes.get(key);
        return value == null ? fallback : value.toString();
    }

    public synchronized double decimal(String key, double fallback) {
        Object value = attributes.get(key);
        if (value instanceof Number number) return number.doubleValue();
        if (value == null) return fallback;
        try { return Double.parseDouble(value.toString()); }
        catch (NumberFormatException ignored) { return fallback; }
    }

    public synchronized Map<String, Object> snapshot() {
        Map<String, Object> copy = new LinkedHashMap<>(attributes);
        copy.put("_type", "AuctionSnapshot");
        copy.put("_revision", revision);
        return Collections.unmodifiableMap(copy);
    }

    public synchronized boolean has(String key) { return attributes.containsKey(key); }
    public synchronized int size() { return attributes.size(); }
    public synchronized void clear() { attributes.clear(); revision++; }

    private static Object freeze(Object value) {
        if (value instanceof Map<?, ?> map) return Map.copyOf(map);
        if (value instanceof List<?> list) return List.copyOf(list);
        return value;
    }

    public AuctionSnapshot() {}
}
