package net.fc.ec3.mock;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class OrderAnalyzer {
    public record Summary(int total, int active, double exposure, Map<Order.Status, Long> byStatus) {}

    public Summary summarize(List<Order> orders) {
        EnumMap<Order.Status, Long> counts = new EnumMap<>(Order.Status.class);
        double exposure = 0;
        int active = 0;
        int total = 0;
        if (orders != null) for (Order order : orders) {
            if (order == null) continue;
            total++;
            counts.merge(order.status(), 1L, Long::sum);
            if (order.status() == Order.Status.DRAFT || order.status() == Order.Status.QUEUED) {
                active++;
                exposure += order.total();
            }
        }
        return new Summary(total, active, exposure, Map.copyOf(counts));
    }

    public boolean exceedsExposure(List<Order> orders, double limit) {
        return limit >= 0 && summarize(orders).exposure() > limit;
    }
}
