package net.fc.ec3.mock;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public final class AuctionAnalyzer {
    public record Result(Auction auction, double referencePrice, double discount, double valueScore) {}
    private long examined;

    public List<Result> rank(List<Auction> listings, double referencePrice, long now, long maxAge) {
        if (listings == null || referencePrice <= 0) return List.of();
        List<Result> ranked = new ArrayList<>();
        for (Auction auction : listings) {
            examined++;
            if (auction == null || !auction.isOpen(now) || !auction.isFresh(now, maxAge)) continue;
            double discount = 1.0 - auction.unitPrice() / referencePrice;
            if (discount <= 0) continue;
            double urgency = auction.expiresAt() == 0 ? 0 : 1.0 / Math.max(1, auction.remainingMillis(now));
            double score = discount * 100.0 + Math.min(10, urgency * 100000.0);
            ranked.add(new Result(auction, referencePrice, discount, score));
        }
        ranked.sort(Comparator.comparingDouble(Result::valueScore).reversed());
        return List.copyOf(ranked);
    }

    public Optional<Result> top(List<Auction> listings, double referencePrice, long now, long maxAge) {
        return rank(listings, referencePrice, now, maxAge).stream().findFirst();
    }

    public long examinedCount() { return examined; }
    public void resetCount() { examined = 0; }
}
