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

public final class SnipeScheduler {
    public static final String COMPONENT = "SnipeScheduler";
    private final Deque<Map<String, Object>> pending = new ArrayDeque<>();
    private final Map<String, Integer> attempts = new LinkedHashMap<>();
    private String phase = "IDLE";
    private long revision;

    public synchronized boolean enqueue(Map<String, Object> item) {
        if (item == null || item.isEmpty()) return false;
        Map<String, Object> copy = new LinkedHashMap<>(item);
        Object id = copy.getOrDefault("id", Integer.toString(pending.size() + 1));
        copy.put("id", id.toString());
        pending.addLast(Collections.unmodifiableMap(copy));
        attempts.putIfAbsent(id.toString(), 0);
        revision++;
        return true;
    }

    public synchronized Optional<Map<String, Object>> advance() {
        Map<String, Object> next = pending.pollFirst();
        if (next == null) { phase = "EMPTY"; return Optional.empty(); }
        String id = String.valueOf(next.get("id"));
        attempts.merge(id, 1, Integer::sum);
        phase = "PREVIEW";
        revision++;
        return Optional.of(next);
    }

    public synchronized List<Map<String, Object>> pending() {
        return List.copyOf(pending);
    }

    public synchronized Map<String, Object> checkpoint() {
        Map<String, Object> state = new LinkedHashMap<>();
        state.put("component", "SnipeScheduler");
        state.put("phase", phase);
        state.put("revision", revision);
        state.put("pending", pending.size());
        state.put("attempts", Map.copyOf(attempts));
        return Collections.unmodifiableMap(state);
    }

    public synchronized void clearPreview() {
        pending.clear();
        attempts.clear();
        phase = "IDLE";
        revision++;
    }

    public SnipeScheduler() {}
}
