
package net.fc.ec3;

import net.fc.ec3.Config;

public final class EC3Client {
    public static Config CONFIG;

    private EC3Client() {
    }

    public static void setBettingEnabled(boolean on) {
        if (CONFIG == null) {
            return;
        }
        EC3Client.CONFIG.bettingEnabled = on;
        CONFIG.save();
    }
}


