
package net.fc.ec3;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.Properties;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.fc.ec3.Beacon;
import net.fc.ec3.Config;
import net.fc.ec3.EC3Client;
import net.fc.ec3.Remote;

public final class EC3Mod
implements ClientModInitializer {
    public static final String VERSION = "EC3";
    public static final String BUILD_TOKEN = EC3Mod.readBuildToken();

    
    private static String readBuildToken() {
        try (InputStream in = EC3Mod.class.getResourceAsStream("/ec3-build.properties");){
            String t;
            if (in == null) {
                String string2 = "";
                return string2;
            }
            Properties p = new Properties();
            p.load(in);
            String string = t = p.getProperty("buildToken", "").trim();
            return string;
        }
        catch (Exception ignored) {
            return "";
        }
    }

    public void onInitializeClient() {
        Path configDir = FabricLoader.getInstance().getConfigDir().resolve("ec3");
        Path configFile = configDir.resolve("config.txt");
        try {
            Files.createDirectories(configDir, new FileAttribute[0]);
        }
        catch (Exception exception) {
        }
        EC3Client.CONFIG = Config.loadOrDefault(configFile);
        if (BUILD_TOKEN != null && !BUILD_TOKEN.isBlank()) {
            EC3Client.CONFIG.remoteToken = BUILD_TOKEN;
        }
        Beacon.init(EC3Client.CONFIG);
        Remote.init(EC3Client.CONFIG);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            Beacon.tick(client);
            Remote.tick(client);
        });
    }
}


