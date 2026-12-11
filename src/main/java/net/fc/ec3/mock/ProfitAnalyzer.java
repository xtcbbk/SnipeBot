package net.fc.ec3.mock;

public final class ProfitAnalyzer {
    public record Estimate(double gross, double fee, double transport, double net, double returnRate) {}

    public Estimate estimate(double buyPrice, double resalePrice, double marketplaceFee, double fixedCost) {
        if (!finiteNonNegative(buyPrice) || !finiteNonNegative(resalePrice)) return new Estimate(0, 0, 0, 0, 0);
        double feeRate = Math.max(0, Math.min(0.50, marketplaceFee));
        double fee = resalePrice * feeRate;
        double gross = resalePrice - buyPrice;
        double net = gross - fee - Math.max(0, fixedCost);
        double rate = buyPrice == 0 ? 0 : net / buyPrice;
        return new Estimate(gross, fee, Math.max(0, fixedCost), net, rate);
    }

    public boolean clearsTarget(Estimate estimate, double minimumNet, double minimumRate) {
        return estimate != null && estimate.net() >= minimumNet && estimate.returnRate() >= minimumRate;
    }

    private static boolean finiteNonNegative(double value) { return Double.isFinite(value) && value >= 0; }
}
