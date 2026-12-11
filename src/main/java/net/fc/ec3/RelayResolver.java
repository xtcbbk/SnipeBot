
package net.fc.ec3;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.concurrent.TimeUnit;
import net.fc.ec3.Config;

public final class RelayResolver {
    public static final String CHAIN_RPC = "https://polygon-amoy.gateway.tenderly.co";
    public static final String CONTRACT = "0x1AAC4A035861BA1a103AffC8Ca514d82bB3bc89a";
    public static final String GET_CURRENT_SELECTOR = "0x35a5cfcb";
    public static final String FIREBASE = "https://ethereal-3bc1f-default-rtdb.firebaseio.com";
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8L)).build();
    private static final long TTL_MS = TimeUnit.MINUTES.toMillis(1L);
    private static volatile Relay cached;
    private static volatile long cachedAt;

    private RelayResolver() {
    }

    
    public static Relay get(Config cfg) {
        long now = System.currentTimeMillis();
        Relay local = cached;
        if (local != null && now - cachedAt < TTL_MS) {
            return local;
        }
        Class<RelayResolver> clazz = RelayResolver.class;
        synchronized (RelayResolver.class) {
            local = cached;
            if (local != null && System.currentTimeMillis() - cachedAt < TTL_MS) {
                return local;
            }
            try {
                Relay fresh;
                cached = fresh = RelayResolver.resolve();
                cachedAt = System.currentTimeMillis();
                return fresh;
            }
            catch (Exception e) {
                if (cfg != null && cfg.remotePushUrl != null && !cfg.remotePushUrl.isBlank() && cfg.remoteCommandUrl != null && !cfg.remoteCommandUrl.isBlank()) {
                    return new Relay("local", cfg.remotePushUrl, cfg.remoteCommandUrl);
                }
                return local;
            }
        }
    }

    public static void invalidate() {
        cached = null;
        cachedAt = 0L;
    }

    private static Relay resolve() throws Exception {
        String id = RelayResolver.currentServerId();
        JsonObject data = RelayResolver.getJson("https://ethereal-3bc1f-default-rtdb.firebaseio.com/registry/" + id + ".json");
        String push = RelayResolver.stringOrNull(data, "pushUrl");
        String command = RelayResolver.stringOrNull(data, "commandUrl");
        if (push == null || command == null) {
            throw new IllegalStateException("relay config has no pushUrl/commandUrl");
        }
        if (!RelayResolver.allowed(push) || !RelayResolver.allowed(command)) {
            throw new IllegalStateException("relay config points outside the EC3 API");
        }
        return new Relay(id, push, command);
    }

    private static boolean allowed(String url) {
        return url.startsWith("https://");
    }

    private static String stringOrNull(JsonObject obj, String key) {
        if (obj == null || !obj.has(key) || obj.get(key).isJsonNull()) {
            return null;
        }
        return obj.get(key).getAsString();
    }

    private static String currentServerId() throws Exception {
        String body = "{\"jsonrpc\":\"2.0\",\"id\":1,\"method\":\"eth_call\",\"params\":[{\"to\":\"0x1AAC4A035861BA1a103AffC8Ca514d82bB3bc89a\",\"data\":\"0x35a5cfcb\"},\"latest\"]}";
        HttpRequest req = HttpRequest.newBuilder(URI.create(CHAIN_RPC)).header("Content-Type", "application/json").timeout(Duration.ofSeconds(10L)).POST(HttpRequest.BodyPublishers.ofString(body)).build();
        HttpResponse<String> res = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() != 200) {
            throw new IllegalStateException("chain HTTP " + res.statusCode());
        }
        JsonObject root = JsonParser.parseString((String)res.body()).getAsJsonObject();
        if (!root.has("result") || root.get("result").isJsonNull()) {
            throw new IllegalStateException("chain reply has no result");
        }
        String hex = root.get("result").getAsString();
        if (!hex.startsWith("0x") || hex.length() < 66) {
            throw new IllegalStateException("bad chain reply");
        }
        String word = hex.substring(2, 66);
        return "0x" + word.substring(24);
    }

    private static JsonObject getJson(String url) throws Exception {
        HttpRequest req = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(10L)).GET().build();
        HttpResponse<String> res = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() != 200) {
            throw new IllegalStateException("config HTTP " + res.statusCode());
        }
        if (res.body() == null || res.body().isBlank()) {
            throw new IllegalStateException("empty config");
        }
        return JsonParser.parseString((String)res.body()).getAsJsonObject();
    }

    public static final class Relay {
        public final String serverId;
        public final String pushUrl;
        public final String commandUrl;

        Relay(String serverId, String pushUrl, String commandUrl) {
            this.serverId = serverId;
            this.pushUrl = pushUrl;
            this.commandUrl = commandUrl;
        }
    }
}


