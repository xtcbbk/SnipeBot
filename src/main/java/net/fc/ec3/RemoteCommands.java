
package net.fc.ec3;

import net.fc.ec3.Beacon;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerList;
import net.minecraft.client.multiplayer.resolver.ServerAddress;

public final class RemoteCommands {
    private RemoteCommands() {
    }

    public static String apply(Minecraft mc, Cmd c) {
        String a;
        if (c == null || c.action == null) {
            return "no action";
        }
        switch (a = c.action.trim().toLowerCase()) {
            case "ping": {
                return "pong";
            }
            case "remotenow": {
                Beacon.pushNow(mc);
                return "state pushed";
            }
            case "chat": {
                if (mc.player == null) {
                    return "not in world";
                }
                if (c.text == null || c.text.isBlank()) {
                    return "nothing to say";
                }
                mc.player.connection.sendChat(c.text);
                return "said: " + c.text;
            }
            case "cmd": 
            case "command": {
                if (mc.player == null) {
                    return "not in world";
                }
                if (c.text == null || c.text.isBlank()) {
                    return "no command";
                }
                mc.player.connection.sendCommand(RemoteCommands.stripSlash(c.text));
                return "ran /" + RemoteCommands.stripSlash(c.text);
            }
            case "send": {
                if (mc.player == null) {
                    return "not in world";
                }
                if (c.text == null || c.text.isBlank()) {
                    return "nothing to send";
                }
                String line = c.text.trim();
                if (line.startsWith("/")) {
                    mc.player.connection.sendCommand(line.substring(1));
                    return "ran /" + line.substring(1);
                }
                mc.player.connection.sendChat(line);
                return "said: " + line;
            }
            case "disconnect": 
            case "logout": 
            case "logoff": {
                if (mc.level == null) {
                    return "not in world";
                }
                mc.disconnect((Screen)new TitleScreen(), false);
                return "disconnected";
            }
            case "join": 
            case "connect": {
                if (c.text == null || c.text.isBlank()) {
                    return "join needs a server";
                }
                return RemoteCommands.joinServer(mc, c.text.trim());
            }
        }
        return "unknown action: " + a;
    }

    private static String joinServer(Minecraft mc, String query) {
        ServerData sd = RemoteCommands.resolveServer(mc, query);
        String addressStr = sd != null ? sd.ip : query;
        String string = addressStr;
        if (addressStr == null || addressStr.isBlank() || !ServerAddress.isValidAddress((String)addressStr)) {
            return "bad server address: " + query;
        }
        ServerAddress address = ServerAddress.parseString((String)addressStr);
        ServerData data = sd != null ? sd : new ServerData("Casino join", addressStr, ServerData.Type.OTHER);
        ServerData serverData = data;
        if (mc.level != null) {
            mc.disconnect((Screen)new TitleScreen(), false);
            new Thread(() -> {
                try {
                    Thread.sleep(1500L);
                }
                catch (InterruptedException ignored) {
                    return;
                }
                mc.execute(() -> RemoteCommands.startConnecting(mc, address, data));
            }, "ncho-rejoin").start();
            return "leaving current server, then connecting to " + data.ip;
        }
        try {
            RemoteCommands.startConnecting(mc, address, data);
        }
        catch (Throwable t) {
            return "connect failed: " + t.getMessage();
        }
        return "connecting to " + data.ip;
    }

    private static void startConnecting(Minecraft mc, ServerAddress address, ServerData data) {
        ConnectScreen.startConnecting((Screen)new JoinMultiplayerScreen((Screen)new TitleScreen()), (Minecraft)mc, (ServerAddress)address, (ServerData)data, (boolean)false, null);
    }

    private static ServerData resolveServer(Minecraft mc, String q) {
        try {
            ServerList list = new ServerList(mc);
            list.load();
            for (int i = 0; i < list.size(); ++i) {
                ServerData sd = list.get(i);
                if (sd == null || !q.equalsIgnoreCase(sd.name) && !q.equalsIgnoreCase(sd.ip)) continue;
                return sd;
            }
        }
        catch (Throwable throwable) {
        }
        return null;
    }

    private static String stripSlash(String s) {
        String t = s.trim();
        return t.startsWith("/") ? t.substring(1) : t;
    }

    public static final class Cmd {
        public long id;
        public String action;
        public String text;
        public Double x;
        public Double y;
        public Double z;
        public Boolean flag;
        public Integer n;
        public String source;

        public String describe() {
            StringBuilder sb = new StringBuilder(this.action == null ? "?" : this.action);
            if (this.text != null && !this.text.isBlank()) {
                sb.append(' ').append(this.text);
            }
            return sb.toString();
        }
    }
}


