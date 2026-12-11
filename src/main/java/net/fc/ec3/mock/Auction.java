package net.fc.ec3.mock;

import java.util.Locale;
import java.util.Objects;

public final class Auction {
    private final String listingId;
    private final String itemId;
    private final String seller;
    private final double price;
    private final int quantity;
    private final long expiresAt;
    private final long observedAt;

    public Auction(String listingId, String itemId, String seller, double price, int quantity, long expiresAt, long observedAt) {
        this.listingId = required(listingId);
        this.itemId = required(itemId).toLowerCase(Locale.ROOT);
        this.seller = required(seller);
        if (!Double.isFinite(price) || price <= 0) throw new IllegalArgumentException("price");
        if (quantity < 1) throw new IllegalArgumentException("quantity");
        this.price = price;
        this.quantity = quantity;
        this.expiresAt = Math.max(0, expiresAt);
        this.observedAt = Math.max(0, observedAt);
    }

    public boolean isOpen(long now) { return expiresAt == 0 || now < expiresAt; }
    public boolean isFresh(long now, long maxAge) { return now >= observedAt && now - observedAt <= maxAge; }
    public double unitPrice() { return price / quantity; }
    public boolean under(double ceiling) { return ceiling > 0 && unitPrice() <= ceiling; }
    public long remainingMillis(long now) { return expiresAt == 0 ? Long.MAX_VALUE : Math.max(0, expiresAt - now); }
    public String listingId() { return listingId; }
    public String itemId() { return itemId; }
    public String seller() { return seller; }
    public double price() { return price; }
    public int quantity() { return quantity; }
    public long expiresAt() { return expiresAt; }
    public long observedAt() { return observedAt; }

    private static String required(String value) {
        Objects.requireNonNull(value);
        if (value.isBlank()) throw new IllegalArgumentException("blank value");
        return value.trim();
    }
}
