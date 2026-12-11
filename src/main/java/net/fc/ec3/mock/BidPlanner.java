package net.fc.ec3.mock;

import java.util.Optional;

public final class BidPlanner {
    public record Proposal(String listingId, double amount, double expectedMargin, boolean withinBudget) {}

    public Optional<Proposal> prepare(Auction auction, double referencePrice, double available, double reserve) {
        if (auction == null || referencePrice <= 0 || available <= 0 || reserve < 0) return Optional.empty();
        double conservativeLimit = Math.min(available, referencePrice * 0.82);
        double proposed = Math.max(0, Math.min(auction.price(), conservativeLimit));
        if (proposed <= reserve || proposed >= referencePrice) return Optional.empty();
        double margin = referencePrice - proposed;
        return Optional.of(new Proposal(auction.listingId(), proposed, margin, proposed <= available));
    }
}
