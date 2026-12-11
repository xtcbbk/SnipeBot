package net.fc.ec3.mock;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Optional;

public final class SnipeEngine {
    public record Candidate(Snipe rule, Auction auction, double referencePrice, double discount) {}
    private final Deque<Candidate> previewQueue = new ArrayDeque<>();
    private long evaluated;

    public synchronized boolean inspect(Snipe rule, Auction auction, double referencePrice) {
        evaluated++;
        if (rule == null || auction == null || !rule.matches(auction, referencePrice)) return false;
        previewQueue.addLast(new Candidate(rule, auction, referencePrice, rule.discountFor(auction, referencePrice)));
        return true;
    }

    public synchronized Optional<Candidate> nextPreview() { return Optional.ofNullable(previewQueue.pollFirst()); }
    public synchronized List<Candidate> pendingPreview() { return List.copyOf(new ArrayList<>(previewQueue)); }
    public synchronized long evaluatedCount() { return evaluated; }
    public synchronized void discardPreview() { previewQueue.clear(); }
}
