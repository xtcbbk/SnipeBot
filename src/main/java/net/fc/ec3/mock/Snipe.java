package net.fc.ec3.mock;

import java.util.Locale;

public final class Snipe {
    private final String itemQuery;
    private final double maxUnitPrice;
    private final double minDiscount;
    private final int minimumQuantity;
    private final boolean enabled;

    public Snipe(String itemQuery, double maxUnitPrice, double minDiscount, int minimumQuantity, boolean enabled) {
        if (itemQuery == null || itemQuery.isBlank()) throw new IllegalArgumentException("itemQuery");
        if (maxUnitPrice <= 0 || !Double.isFinite(maxUnitPrice)) throw new IllegalArgumentException("maxUnitPrice");
        this.itemQuery = itemQuery.trim().toLowerCase(Locale.ROOT);
        this.maxUnitPrice = maxUnitPrice;
        this.minDiscount = Math.max(0, Math.min(0.99, minDiscount));
        this.minimumQuantity = Math.max(1, minimumQuantity);
        this.enabled = enabled;
    }

    public boolean matches(Auction auction, double referencePrice) {
        if (!enabled || auction == null || auction.quantity() < minimumQuantity) return false;
        if (!auction.itemId().contains(itemQuery) || auction.unitPrice() > maxUnitPrice) return false;
        if (referencePrice <= 0 || !Double.isFinite(referencePrice)) return false;
        double discount = 1.0 - auction.unitPrice() / referencePrice;
        return discount >= minDiscount;
    }

    public double discountFor(Auction auction, double referencePrice) {
        if (auction == null || referencePrice <= 0) return 0;
        return Math.max(0, 1.0 - auction.unitPrice() / referencePrice);
    }

    public String itemQuery() { return itemQuery; }
    public double maxUnitPrice() { return maxUnitPrice; }
    public double minDiscount() { return minDiscount; }
    public int minimumQuantity() { return minimumQuantity; }
    public boolean enabled() { return enabled; }
}
