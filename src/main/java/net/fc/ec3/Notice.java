
package net.fc.ec3;

import java.util.function.BiConsumer;

public final class Notice {
    private static volatile String left = "";
    private static volatile String right = "";
    private static volatile long until = 0L;
    private static volatile long seq = 0L;
    public static volatile BiConsumer<String, Integer> hook;

    public static void show(String message, int seconds) {
        if (message == null || message.isEmpty()) {
            return;
        }
        if (hook != null) {
            hook.accept(message, seconds);
        }
        String l = message;
        String r = "";
        int cut = message.indexOf(" \u00a78\u00b7 ");
        if (cut > 0) {
            l = message.substring(0, cut);
            r = message.substring(cut + 5);
        }
        left = l;
        right = r;
        until = System.currentTimeMillis() + (long)Math.max(1, seconds) * 1000L;
        ++seq;
    }

    public static boolean live() {
        return System.currentTimeMillis() < until;
    }

    public static long seq() {
        return seq;
    }

    public static String left() {
        return left;
    }

    public static String right() {
        return right;
    }

    public static float fade() {
        long remaining = until - System.currentTimeMillis();
        if (remaining <= 0L) {
            return 0.0f;
        }
        return remaining >= 1000L ? 1.0f : (float)remaining / 1000.0f;
    }

    private Notice() {
    }
}


