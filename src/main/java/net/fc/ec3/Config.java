
package net.fc.ec3;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;
import java.util.function.LongConsumer;
import java.util.function.LongSupplier;
import java.util.function.Supplier;

public final class Config {
    public String remotePushUrl = "";
    public String remoteCommandUrl = "";
    public static final String DEFAULT_REMOTE_TOKEN = "ec3-vercel-token";
    public String remoteToken = "ec3-vercel-token";
    public int remotePollSeconds = 25;
    public int remoteRetryMs = 3000;
    public int remoteMinMs = 400;
    public int remoteIdleSeconds = 20;
    public boolean beaconInventory = true;
    public boolean beaconRadar = true;
    public int noticeSeconds = 6;
    public boolean hudOutline = true;
    public boolean nachoFontMenu = false;
    public boolean nachoFontHud = false;
    public boolean masterHide = false;
    public int menuScale = 100;
    public String menuLayout = "";
    public boolean bettingEnabled = false;
    public String bettingMode = "GAMBLE";
    public String bettingTitle = "The Red Room";
    public long bettingMinBet = 0L;
    public long bettingMaxBet = 0L;
    public double bettingMultiplier = 2.0;
    public int bettingSession = 1;
    public int bettingAuctionSeconds = 120;
    public long bettingAuctionMinBid = 5000000L;
    public long bettingAuctionIncrement = 100000L;
    public int bettingStreamDelaySeconds = 20;
    public boolean bettingAutoRefund = false;
    public Anchor betHudAnchor = Anchor.TOP_LEFT;
    public int betHudX = 8;
    public int betHudY = 8;
    public int betHudScale = 100;
    public String betHudHidden = "";
    public String betHudPartSizes = "";
    public double betHudBoundL = 0.0;
    public double betHudBoundT = 0.0;
    public double betHudBoundR = 1.0;
    public double betHudBoundB = 1.0;
    public String betThemeColors = "";
    public String betThemeSizes = "";
    public String betGameColors = "";
    public boolean betCoinOn = true;
    public int betCoinMs = 520;
    public boolean betNoticeOn = true;
    public int betNoticeX = 0;
    public int betNoticeY = 80;
    public int betNoticeScale = 100;
    public int betNoticeSecs = 3;
    public int bettingHudRows = 3;
    public boolean bettingShowPayouts = true;
    public String bettingGameFees = "";
    public long bettingTagStep = 0L;
    public String betOverlayTop = "";
    public String betOverlayGiven = "";
    public String betOverlayBal = "";
    public String betOverlayBoard = "";
    public String betAuctionStage = "";
    public long bettingAuctionWorth = 0L;
    public int bettingAuctionKind = 0;
    public String bettingAuctionItemName = "";
    public String betPace = "";
    public String betGroup = "";
    public String betGamesCard = "";
    public boolean betMarkerOn = true;
    public String betMarkerText = "\u2500\u2500\u2500\u2500\u2500\u2500\u2500 BET {time} \u2500\u2500\u2500\u2500\u2500\u2500\u2500";
    public String betMarkerColor = "FFB84A";
    public String betMarkerFade = "";
    public boolean betMarkerBold = false;
    public String betCardLook = "";
    public String betAuction = "";
    public long betGivenBase = 0L;
    public boolean bettingWinAutoPay = false;
    public boolean bettingNoDoubling = false;
    public boolean bettingDoubleRefund = false;
    public boolean bettingCloseDoubleRefund = true;
    public double bettingDoubleFrom = 1.95;
    public double bettingDoubleTo = 2.1;
    public double bettingCloseFrom = 1.75;
    public double bettingCloseTo = 2.3;
    public double bettingDoubleWindowMin = 5.0;
    public String autofillMsg = "";
    public String autofillPay = "";
    public String autofillTpa = "";
    public String autofillTpahere = "";
    public String autofillBal = "";
    public String autofillBet = "";
    public String autofillMore = "";
    private final Path file;
    private final Map<String, Consumer<String>> readers = new LinkedHashMap<String, Consumer<String>>();
    private final Map<String, Supplier<String>> writers = new LinkedHashMap<String, Supplier<String>>();
    public static volatile BiConsumer<Config, Boolean> saveHook;

    public boolean betPartOn(String key) {
        if (this.betHudHidden == null || this.betHudHidden.isBlank()) {
            return true;
        }
        for (String k : this.betHudHidden.split(",")) {
            if (!k.trim().equalsIgnoreCase(key)) continue;
            return false;
        }
        return true;
    }

    public void setBetPart(String key, boolean on) {
        LinkedHashSet<String> hid = new LinkedHashSet<String>();
        if (this.betHudHidden != null) {
            for (String k : this.betHudHidden.split(",")) {
                if (k.isBlank()) continue;
                hid.add(k.trim().toLowerCase(Locale.ROOT));
            }
        }
        if (on) {
            hid.remove(key.toLowerCase(Locale.ROOT));
        } else {
            hid.add(key.toLowerCase(Locale.ROOT));
        }
        this.betHudHidden = String.join((CharSequence)",", hid);
    }

    public int betPartSize(String key) {
        if (this.betHudPartSizes == null || this.betHudPartSizes.isBlank()) {
            return 100;
        }
        for (String kv : this.betHudPartSizes.split(",")) {
            int eq = kv.indexOf(61);
            if (eq <= 0 || !kv.substring(0, eq).trim().equalsIgnoreCase(key)) continue;
            try {
                return Math.max(50, Math.min(300, Integer.parseInt(kv.substring(eq + 1).trim())));
            }
            catch (NumberFormatException e) {
                return 100;
            }
        }
        return 100;
    }

    public void setBetPartSize(String key, int pct) {
        pct = Math.max(50, Math.min(300, pct));
        LinkedHashMap<String, Integer> m = new LinkedHashMap<String, Integer>();
        if (this.betHudPartSizes != null) {
            for (String kv : this.betHudPartSizes.split(",")) {
                int eq = kv.indexOf(61);
                if (eq <= 0) continue;
                try {
                    m.put(kv.substring(0, eq).trim().toLowerCase(Locale.ROOT), Integer.parseInt(kv.substring(eq + 1).trim()));
                }
                catch (NumberFormatException numberFormatException) {
                }
            }
        }
        if (pct == 100) {
            m.remove(key.toLowerCase(Locale.ROOT));
        } else {
            m.put(key.toLowerCase(Locale.ROOT), pct);
        }
        StringBuilder sb = new StringBuilder();
        for (Map.Entry e : m.entrySet()) {
            if (sb.length() > 0) {
                sb.append(',');
            }
            sb.append((String)e.getKey()).append('=').append(e.getValue());
        }
        this.betHudPartSizes = sb.toString();
    }

    public float betHudScaleFactor() {
        int v = this.betHudScale <= 0 ? 100 : this.betHudScale;
        return Math.max(0.5f, Math.min(2.5f, (float)v / 100.0f));
    }

    public Config(Path file) {
        this.file = file;
        this.declare();
    }

    private void declare() {
        this.str("remotePushUrl", () -> this.remotePushUrl, v -> {
            this.remotePushUrl = v;
        });
        this.str("remoteCommandUrl", () -> this.remoteCommandUrl, v -> {
            this.remoteCommandUrl = v;
        });
        this.str("remoteToken", () -> this.remoteToken, v -> {
            if (!v.isEmpty()) {
                this.remoteToken = v;
            }
        });
        this.num("remotePollSeconds", () -> this.remotePollSeconds, v -> {
            this.remotePollSeconds = (int)v;
        });
        this.num("remoteRetryMs", () -> this.remoteRetryMs, v -> {
            this.remoteRetryMs = (int)v;
        });
        this.num("remoteMinMs", () -> this.remoteMinMs, v -> {
            this.remoteMinMs = (int)v;
        });
        this.num("remoteIdleSeconds", () -> this.remoteIdleSeconds, v -> {
            this.remoteIdleSeconds = (int)v;
        });
        this.bool("beaconInventory", () -> this.beaconInventory, v -> {
            this.beaconInventory = v;
        });
        this.bool("beaconRadar", () -> this.beaconRadar, v -> {
            this.beaconRadar = v;
        });
        this.num("noticeSeconds", () -> this.noticeSeconds, v -> {
            this.noticeSeconds = (int)Math.max(1L, v);
        });
        this.bool("hudOutline", () -> this.hudOutline, v -> {
            this.hudOutline = v;
        });
        this.bool("nachoFontMenu", () -> this.nachoFontMenu, v -> {
            this.nachoFontMenu = v;
        });
        this.bool("nachoFontHud", () -> this.nachoFontHud, v -> {
            this.nachoFontHud = v;
        });
        this.bool("masterHide", () -> this.masterHide, v -> {
            this.masterHide = v;
        });
        this.num("menuScale", () -> this.menuScale, v -> {
            this.menuScale = (int)Config.clamp(v, 50.0, 150.0);
        });
        this.str("menuLayout", () -> this.menuLayout, v -> {
            this.menuLayout = v;
        });
        this.bool("bettingEnabled", () -> this.bettingEnabled, v -> {
            this.bettingEnabled = v;
        });
        this.str("bettingMode", () -> this.bettingMode, v -> {
            this.bettingMode = v.toUpperCase(Locale.ROOT).startsWith("A") ? "AUCTION" : "GAMBLE";
        });
        this.str("bettingTitle", () -> this.bettingTitle, v -> {
            this.bettingTitle = v;
        });
        this.num("bettingMinBet", () -> this.bettingMinBet, v -> {
            this.bettingMinBet = Math.max(0L, v);
        });
        this.num("bettingMaxBet", () -> this.bettingMaxBet, v -> {
            this.bettingMaxBet = Math.max(0L, v);
        });
        this.dec("bettingMultiplier", () -> this.bettingMultiplier, v -> {
            this.bettingMultiplier = Config.clamp(v, 0.5, 1000.0);
        });
        this.num("bettingSession", () -> this.bettingSession, v -> {
            this.bettingSession = (int)Math.max(1L, v);
        });
        this.num("bettingAuctionSeconds", () -> this.bettingAuctionSeconds, v -> {
            this.bettingAuctionSeconds = (int)Config.clamp(v, 5.0, 86400.0);
        });
        this.num("bettingAuctionMinBid", () -> this.bettingAuctionMinBid, v -> {
            this.bettingAuctionMinBid = Math.max(0L, v);
        });
        this.num("bettingAuctionIncrement", () -> this.bettingAuctionIncrement, v -> {
            this.bettingAuctionIncrement = Math.max(1L, v);
        });
        this.num("bettingStreamDelaySeconds", () -> this.bettingStreamDelaySeconds, v -> {
            this.bettingStreamDelaySeconds = (int)Config.clamp(v, 0.0, 120.0);
        });
        this.bool("bettingAutoRefund", () -> this.bettingAutoRefund, v -> {
            this.bettingAutoRefund = v;
        });
        this.str("betHudAnchor", () -> this.betHudAnchor.name(), v -> {
            this.betHudAnchor = Anchor.valueOf(v.toUpperCase(Locale.ROOT));
        });
        this.num("betHudX", () -> this.betHudX, v -> {
            this.betHudX = (int)v;
        });
        this.num("betHudY", () -> this.betHudY, v -> {
            this.betHudY = (int)v;
        });
        this.num("betHudScale", () -> this.betHudScale, v -> {
            this.betHudScale = (int)Config.clamp(v, 50.0, 250.0);
        });
        this.str("betHudHidden", () -> this.betHudHidden, v -> {
            this.betHudHidden = v;
        });
        this.str("betHudPartSizes", () -> this.betHudPartSizes, v -> {
            this.betHudPartSizes = v;
        });
        this.dec("betHudBoundL", () -> this.betHudBoundL, v -> {
            this.betHudBoundL = Config.clamp(v, 0.0, 1.0);
        });
        this.dec("betHudBoundT", () -> this.betHudBoundT, v -> {
            this.betHudBoundT = Config.clamp(v, 0.0, 1.0);
        });
        this.dec("betHudBoundR", () -> this.betHudBoundR, v -> {
            this.betHudBoundR = Config.clamp(v, 0.0, 1.0);
        });
        this.dec("betHudBoundB", () -> this.betHudBoundB, v -> {
            this.betHudBoundB = Config.clamp(v, 0.0, 1.0);
        });
        this.str("betThemeColors", () -> this.betThemeColors, v -> {
            this.betThemeColors = v;
        });
        this.str("betThemeSizes", () -> this.betThemeSizes, v -> {
            this.betThemeSizes = v;
        });
        this.str("betGameColors", () -> this.betGameColors, v -> {
            this.betGameColors = v;
        });
        this.bool("betCoinOn", () -> this.betCoinOn, v -> {
            this.betCoinOn = v;
        });
        this.num("betCoinMs", () -> this.betCoinMs, v -> {
            this.betCoinMs = (int)Config.clamp(v, 250.0, 1500.0);
        });
        this.bool("betNoticeOn", () -> this.betNoticeOn, v -> {
            this.betNoticeOn = v;
        });
        this.num("betNoticeX", () -> this.betNoticeX, v -> {
            this.betNoticeX = (int)v;
        });
        this.num("betNoticeY", () -> this.betNoticeY, v -> {
            this.betNoticeY = (int)Math.max(0L, v);
        });
        this.num("betNoticeScale", () -> this.betNoticeScale, v -> {
            this.betNoticeScale = (int)Config.clamp(v, 50.0, 300.0);
        });
        this.num("betNoticeSecs", () -> this.betNoticeSecs, v -> {
            this.betNoticeSecs = (int)Config.clamp(v, 1.0, 15.0);
        });
        this.num("bettingHudRows", () -> this.bettingHudRows, v -> {
            this.bettingHudRows = (int)Config.clamp(v, 1.0, 30.0);
        });
        this.bool("bettingShowPayouts", () -> this.bettingShowPayouts, v -> {
            this.bettingShowPayouts = v;
        });
        this.str("bettingGameFees", () -> this.bettingGameFees, v -> {
            this.bettingGameFees = v;
        });
        this.num("bettingTagStep", () -> this.bettingTagStep, v -> {
            this.bettingTagStep = Math.max(0L, v);
        });
        this.str("betOverlayTop", () -> this.betOverlayTop, v -> {
            this.betOverlayTop = v;
        });
        this.str("betOverlayGiven", () -> this.betOverlayGiven, v -> {
            this.betOverlayGiven = v;
        });
        this.str("betOverlayBal", () -> this.betOverlayBal, v -> {
            this.betOverlayBal = v;
        });
        this.str("betOverlayBoard", () -> this.betOverlayBoard, v -> {
            this.betOverlayBoard = v;
        });
        this.str("betAuctionStage", () -> this.betAuctionStage, v -> {
            this.betAuctionStage = v;
        });
        this.num("bettingAuctionWorth", () -> this.bettingAuctionWorth, v -> {
            this.bettingAuctionWorth = Math.max(0L, v);
        });
        this.num("bettingAuctionKind", () -> this.bettingAuctionKind, v -> {
            this.bettingAuctionKind = (int)Config.clamp(v, 0.0, 2.0);
        });
        this.str("bettingAuctionItemName", () -> this.bettingAuctionItemName, v -> {
            this.bettingAuctionItemName = v;
        });
        this.str("betPace", () -> this.betPace, v -> {
            this.betPace = v;
        });
        this.str("betGroup", () -> this.betGroup, v -> {
            this.betGroup = v;
        });
        this.str("betGamesCard", () -> this.betGamesCard, v -> {
            this.betGamesCard = v;
        });
        this.bool("betMarkerOn", () -> this.betMarkerOn, v -> {
            this.betMarkerOn = v;
        });
        this.str("betMarkerText", () -> this.betMarkerText, v -> {
            this.betMarkerText = v;
        });
        this.str("betMarkerColor", () -> this.betMarkerColor, v -> {
            this.betMarkerColor = v;
        });
        this.str("betMarkerFade", () -> this.betMarkerFade, v -> {
            this.betMarkerFade = v;
        });
        this.bool("betMarkerBold", () -> this.betMarkerBold, v -> {
            this.betMarkerBold = v;
        });
        this.str("betCardLook", () -> this.betCardLook, v -> {
            this.betCardLook = v;
        });
        this.str("betAuction", () -> this.betAuction, v -> {
            this.betAuction = v;
        });
        this.num("betGivenBase", () -> this.betGivenBase, v -> {
            this.betGivenBase = Math.max(0L, v);
        });
        this.bool("bettingWinAutoPay", () -> this.bettingWinAutoPay, v -> {
            this.bettingWinAutoPay = v;
        });
        this.bool("bettingNoDoubling", () -> this.bettingNoDoubling, v -> {
            this.bettingNoDoubling = v;
        });
        this.bool("bettingDoubleRefund", () -> this.bettingDoubleRefund, v -> {
            this.bettingDoubleRefund = v;
        });
        this.bool("bettingCloseDoubleRefund", () -> this.bettingCloseDoubleRefund, v -> {
            this.bettingCloseDoubleRefund = v;
        });
        this.dec("bettingDoubleFrom", () -> this.bettingDoubleFrom, v -> {
            this.bettingDoubleFrom = v;
        });
        this.dec("bettingDoubleTo", () -> this.bettingDoubleTo, v -> {
            this.bettingDoubleTo = v;
        });
        this.dec("bettingCloseFrom", () -> this.bettingCloseFrom, v -> {
            this.bettingCloseFrom = v;
        });
        this.dec("bettingCloseTo", () -> this.bettingCloseTo, v -> {
            this.bettingCloseTo = v;
        });
        this.dec("bettingDoubleWindowMin", () -> this.bettingDoubleWindowMin, v -> {
            this.bettingDoubleWindowMin = Math.max(0.0, v);
        });
        this.str("autofillMsg", () -> this.autofillMsg, v -> {
            this.autofillMsg = v;
        });
        this.str("autofillPay", () -> this.autofillPay, v -> {
            this.autofillPay = v;
        });
        this.str("autofillTpa", () -> this.autofillTpa, v -> {
            this.autofillTpa = v;
        });
        this.str("autofillTpahere", () -> this.autofillTpahere, v -> {
            this.autofillTpahere = v;
        });
        this.str("autofillBal", () -> this.autofillBal, v -> {
            this.autofillBal = v;
        });
        this.str("autofillBet", () -> this.autofillBet, v -> {
            this.autofillBet = v;
        });
        this.str("autofillMore", () -> this.autofillMore, v -> {
            this.autofillMore = v;
        });
    }

    private void str(String k, Supplier<String> get, Consumer<String> set) {
        this.writers.put(k, get);
        this.readers.put(k, v -> set.accept(v.trim()));
    }

    private void bool(String k, Supplier<Boolean> get, Consumer<Boolean> set) {
        this.writers.put(k, () -> String.valueOf(get.get()));
        this.readers.put(k, v -> set.accept(Boolean.parseBoolean(v.trim())));
    }

    private void num(String k, LongSupplier get, LongConsumer set) {
        this.writers.put(k, () -> String.valueOf(get.getAsLong()));
        this.readers.put(k, v -> set.accept(Long.parseLong(v.trim())));
    }

    private void dec(String k, DoubleSupplier get, DoubleConsumer set) {
        this.writers.put(k, () -> String.valueOf(get.getAsDouble()));
        this.readers.put(k, v -> {
            double d = Double.parseDouble(v.trim());
            if (Double.isFinite(d)) {
                set.accept(d);
            }
        });
    }

    private static double clamp(double v, double lo, double hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    public String get(String k) {
        Supplier<String> w = this.writers.get(k);
        try {
            return w == null ? null : w.get();
        }
        catch (Exception e) {
            return null;
        }
    }

    public void set(String k, String v) {
        Consumer<String> r = this.readers.get(k);
        if (r == null) {
            return;
        }
        try {
            r.accept(v);
        }
        catch (Exception exception) {
        }
    }

    public static Config loadOrDefault(Path file) {
        Config c = new Config(file);
        try {
            if (Files.exists(file, new LinkOption[0])) {
                for (String line : Files.readAllLines(file)) {
                    int eq;
                    if ((line = line.trim()).isEmpty() || line.startsWith("#") || (eq = line.indexOf(61)) < 0) continue;
                    c.set(line.substring(0, eq).trim(), line.substring(eq + 1));
                }
            }
        }
        catch (IOException e) {
            System.err.println("[NACHOLABS] config load failed: " + String.valueOf(e));
        }
        c.remotePushUrl = Config.rehost(c.remotePushUrl);
        c.remoteCommandUrl = Config.rehost(c.remoteCommandUrl);
        c.save();
        return c;
    }

    private static String rehost(String url) {
        String[] olds;
        for (String old : olds = new String[]{"https://ec3.nachosmp.net", "https://ec3.ncholabs.co"}) {
            String rest;
            if (url == null || !url.startsWith(old) || !(rest = url.substring(old.length())).isEmpty() && rest.charAt(0) != '/' && rest.charAt(0) != '?') continue;
            return "https://ec3-panel-fb.ddosbotattack.workers.dev" + rest;
        }
        return url;
    }

    public void save() {
        BiConsumer<Config, Boolean> h = saveHook;
        if (h != null) {
            h.accept(this, true);
        }
        try {
            this.saveNow();
        }
        finally {
            if (h != null) {
                h.accept(this, false);
            }
        }
    }

    private void saveNow() {
        StringBuilder sb = new StringBuilder("# NACHOLABS Casino Helper settings. Edit in-game with /bet.\n");
        for (Map.Entry<String, Supplier<String>> e : this.writers.entrySet()) {
            sb.append(e.getKey()).append('=').append(e.getValue().get()).append('\n');
        }
        try {
            Files.createDirectories(this.file.getParent(), new FileAttribute[0]);
            Files.writeString(this.file, (CharSequence)sb.toString(), new OpenOption[0]);
        }
        catch (IOException e) {
            System.err.println("[NACHOLABS] config save failed: " + String.valueOf(e));
        }
    }

    public static enum Anchor {
        TOP_LEFT("Top left"),
        TOP_RIGHT("Top right"),
        BOTTOM_LEFT("Bottom left"),
        BOTTOM_RIGHT("Bottom right");

        public final String display;

        private Anchor(String d) {
            this.display = d;
        }
    }
}


