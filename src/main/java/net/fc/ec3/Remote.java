
package net.fc.ec3;

import com.google.gson.Gson;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.fc.ec3.Beacon;
import net.fc.ec3.Config;
import net.fc.ec3.RelayResolver;
import net.fc.ec3.RemoteCommands;
import net.minecraft.client.Minecraft;

public final class Remote {
    private static final Gson GSON = new Gson();
    private static Config config;
    private static final Queue<RemoteCommands.Cmd> inbox;
    private static volatile HttpClient client;
    private static volatile Thread poller;
    private static volatile boolean running;
    private static volatile long cursor;
    private static volatile String pollingAs;
    private static volatile String identity;
    private static volatile String lastResult;
    private static volatile long lastOkAt;
    private static volatile int consecutiveFailures;

    private Remote() {
    }

    public static void init(Config c) {
        config = c;
    }

    public static void tick(Minecraft mc) {
        if (config == null) {
            return;
        }
        identity = Beacon.identity(mc);
        RelayResolver.Relay relay = RelayResolver.get(config);
        if (relay != null && relay.commandUrl != null && !relay.commandUrl.isBlank() && identity != null) {
            Remote.ensurePoller();
        } else {
            running = false;
        }
        RemoteCommands.Cmd c = inbox.poll();
        while (c != null) {
            try {
                String res = RemoteCommands.apply(mc, c);
                System.out.println("[NACHOLABS] remote command ok: " + c.describe() + " -> " + res);
            }
            catch (Exception e) {
                System.out.println("[NACHOLABS] remote command failed: " + c.describe() + " \u2014 " + String.valueOf(e));
            }
            c = inbox.poll();
        }
    }

    public static boolean isRunning() {
        return running && poller != null && poller.isAlive();
    }

    public static String lastResult() {
        return lastResult;
    }

    
    private static void ensurePoller() {
        if (running && poller != null && poller.isAlive()) {
            return;
        }
        Class<Remote> clazz = Remote.class;
        Class<Remote> clazz2 = Remote.class;
        synchronized (Remote.class) {
            if (running && poller != null && poller.isAlive()) {
                return;
            }
            running = true;
            client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10L)).build();
            Thread t = new Thread(Remote::loop, "ncho-remote");
            t.setDaemon(true);
            t.start();
            poller = t;
            return;
        }
    }

    private static void loop() {
        while (running) {
            RelayResolver.Relay relay = RelayResolver.get(config);
            if (config == null || relay == null || relay.commandUrl == null || relay.commandUrl.isBlank()) {
                running = false;
                return;
            }
            boolean ok = Remote.pollOnce();
            try {
                Thread.sleep(ok ? 1000L : Math.max(1000L, (long)Remote.config.remoteRetryMs));
            }
            catch (InterruptedException e) {
                return;
            }
        }
    }

    private static boolean pollOnce() {
        try {
            String tok;
            String base;
            RelayResolver.Relay relay;
            int wait = Math.max(5, Remote.config.remotePollSeconds);
            String who = identity;
            if (who == null) {
                return false;
            }
            if (!who.equals(pollingAs)) {
                pollingAs = who;
                cursor = -1L;
            }
            if ((relay = RelayResolver.get(config)) == null || relay.commandUrl == null || relay.commandUrl.isBlank()) {
                return Remote.fail("no relay");
            }
            base = relay.commandUrl;
            String url = base + (base.contains("?") ? "&" : "?") + "since=" + cursor + "&wait=" + wait + "&player=" + URLEncoder.encode(who, StandardCharsets.UTF_8);
            HttpResponse<String> res = Remote.httpGet(url, wait, tok = Remote.config.remoteToken == null || Remote.config.remoteToken.isBlank() ? "ec3-vercel-token" : Remote.config.remoteToken);
            if (res.statusCode() == 401 && !"ec3-vercel-token".equals(tok)) {
                res = Remote.httpGet(url, wait, "ec3-vercel-token");
            }
            if (res.statusCode() != 200) {
                return Remote.fail("HTTP " + res.statusCode());
            }
            Envelope env = (Envelope)GSON.fromJson(res.body(), Envelope.class);
            if (env == null) {
                return Remote.fail("unparseable reply");
            }
            List<RemoteCommands.Cmd> cmds = env.commands == null ? new ArrayList<>() : env.commands;
            cursor = env.cursor;
            for (RemoteCommands.Cmd cmd : cmds) {
                if (cmd == null || cmd.action == null || cmd.action.isBlank()) continue;
                cmd.source = "panel";
                inbox.add(cmd);
            }
            lastResult = "ok";
            lastOkAt = System.currentTimeMillis();
            consecutiveFailures = 0;
            return true;
        }
        catch (Exception e) {
            return Remote.fail(e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }

    private static HttpResponse<String> httpGet(String url, int wait, String tok) throws Exception {
        HttpRequest.Builder b = HttpRequest.newBuilder().uri(URI.create(url)).timeout(Duration.ofSeconds((long)wait + 20L)).GET();
        if (tok != null && !tok.isBlank()) {
            b.header("X-EC3-Token", tok);
        }
        return client.send(b.build(), HttpResponse.BodyHandlers.ofString());
    }

    private static boolean fail(String why) {
        lastResult = why;
        if (++consecutiveFailures <= 3) {
            System.out.println("[NACHOLABS] remote poll failed: " + why);
        }
        return false;
    }

    static {
        inbox = new ConcurrentLinkedQueue<RemoteCommands.Cmd>();
        running = false;
        cursor = -1L;
        pollingAs = null;
        identity = null;
        lastResult = "not started";
        lastOkAt = 0L;
        consecutiveFailures = 0;
    }

    private static final class Envelope {
        long cursor;
        List<RemoteCommands.Cmd> commands;

        private Envelope() {
        }
    }
}


