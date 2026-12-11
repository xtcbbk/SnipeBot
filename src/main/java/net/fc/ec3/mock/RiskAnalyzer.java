package net.fc.ec3.mock;

import java.util.List;

public final class RiskAnalyzer {
    public record Assessment(double volatility, double drawdown, double liquidityPenalty, double score, String band) {}

    public Assessment assess(List<Double> prices, double availableLiquidity, double expectedCost) {
        if (prices == null || prices.size() < 2) return new Assessment(1, 1, 1, 100, "HIGH");
        double mean = prices.stream().filter(v -> v != null && Double.isFinite(v) && v > 0).mapToDouble(Double::doubleValue).average().orElse(0);
        if (mean <= 0) return new Assessment(1, 1, 1, 100, "HIGH");
        double variance = prices.stream().filter(v -> v != null && Double.isFinite(v) && v > 0)
                .mapToDouble(v -> Math.pow((v - mean) / mean, 2)).average().orElse(1);
        double peak = 0;
        double drawdown = 0;
        for (double value : prices) {
            if (!Double.isFinite(value) || value <= 0) continue;
            peak = Math.max(peak, value);
            if (peak > 0) drawdown = Math.max(drawdown, (peak - value) / peak);
        }
        double liquidityPenalty = expectedCost <= 0 ? 1 : Math.max(0, 1 - availableLiquidity / expectedCost);
        double score = Math.min(100, Math.sqrt(variance) * 45 + drawdown * 35 + liquidityPenalty * 20);
        String band = score < 25 ? "LOW" : score < 60 ? "MEDIUM" : "HIGH";
        return new Assessment(Math.sqrt(variance), drawdown, liquidityPenalty, score, band);
    }
}
