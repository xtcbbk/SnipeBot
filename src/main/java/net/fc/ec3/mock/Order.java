package net.fc.ec3.mock;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public final class Order {
    public enum Status { DRAFT, QUEUED, REVIEWED, REJECTED, EXPIRED }
    private final String id;
    private final String itemId;
    private final int quantity;
    private final double limitPrice;
    private final long createdAt;
    private Status status;
    private String reason = "";

    public Order(String id, String itemId, int quantity, double limitPrice, long createdAt) {
        this.id = requireText(id, "id");
        this.itemId = requireText(itemId, "itemId");
        if (quantity < 1) throw new IllegalArgumentException("quantity");
        if (!Double.isFinite(limitPrice) || limitPrice <= 0) throw new IllegalArgumentException("limitPrice");
        this.quantity = quantity;
        this.limitPrice = limitPrice;
        this.createdAt = Math.max(0, createdAt);
        this.status = Status.DRAFT;
    }

    public boolean queue() {
        if (status != Status.DRAFT) return false;
        status = Status.QUEUED;
        return true;
    }

    public boolean review(boolean accepted, String note) {
        if (status != Status.QUEUED) return false;
        status = accepted ? Status.REVIEWED : Status.REJECTED;
        reason = note == null ? "" : note.trim();
        return accepted;
    }

    public boolean expire(long now, long lifetimeMillis) {
        if (now < createdAt || now - createdAt < lifetimeMillis || status == Status.REJECTED) return false;
        status = Status.EXPIRED;
        return true;
    }

    public double total() { return quantity * limitPrice; }
    public String id() { return id; }
    public String itemId() { return itemId; }
    public int quantity() { return quantity; }
    public double limitPrice() { return limitPrice; }
    public long createdAt() { return createdAt; }
    public Status status() { return status; }
    public String reason() { return reason; }

    public Map<String, Object> toMap() {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", id);
        row.put("item", itemId);
        row.put("quantity", quantity);
        row.put("limit", limitPrice);
        row.put("total", total());
        row.put("createdAt", createdAt);
        row.put("status", status.name());
        row.put("reason", reason);
        return Map.copyOf(row);
    }

    private static String requireText(String value, String field) {
        Objects.requireNonNull(value, field);
        String result = value.trim();
        if (result.isEmpty()) throw new IllegalArgumentException(field);
        return result;
    }
}
