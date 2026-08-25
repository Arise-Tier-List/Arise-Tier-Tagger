package com.arise.arisetierlist.model;

import com.arise.arisetierlist.TierCache;
import com.arise.arisetierlist.AriseTierList;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.jetbrains.annotations.Nullable;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.CompletableFuture;

public record PlayerInfo(String id, String name, Map<String, Ranking> rankings, String region, int points,
                         int overall, List<Badge> badges, boolean combatMaster) {
    public record Ranking(int tier, int pos, @Nullable Integer peakTier,
                          @Nullable Integer peakPos, long attained, boolean retired) {
        public int comparableTier() { return tier * 2 + pos; }
        public int comparablePeak() {
            return peakTier == null || peakPos == null ? Integer.MAX_VALUE : peakTier * 2 + peakPos;
        }
        public NamedRanking asNamed(GameMode mode) { return new NamedRanking(mode, this); }

        public static Ranking fromString(String value) {
            if (value == null) return null;
            String v = value.trim().toUpperCase(Locale.ROOT);
            boolean retired = v.startsWith("R");
            if (retired) v = v.substring(1);
            if (!v.startsWith("H") && !v.startsWith("L")) return null;
            int pos = v.charAt(0) == 'H' ? 0 : 1;
            int tier;
            try { tier = Integer.parseInt(v.substring(2)); }
            catch (NumberFormatException e) { return null; }
            if (tier < 1 || tier > 5) return null;
            return new Ranking(tier, pos, null, null, 0L, retired);
        }
    }

    public record NamedRanking(@Nullable GameMode mode, Ranking ranking) {}
    public record Badge(String title, String desc) {}

    private static final Map<String, Integer> REGION_COLORS = Map.of(
            "NA", 0xff6a6e, "EU", 0x6aff6e, "SA", 0xff9900, "AU", 0xf6b26b,
            "ME", 0xffd966, "AS", 0xc27ba0, "AF", 0x674ea7
    );

    public static CompletableFuture<PlayerInfo> search(HttpClient client, String ign) {
        String safe = URLEncoder.encode(ign.trim(), StandardCharsets.UTF_8).replace("+", "%20");
        String base = AriseTierList.getManager().getConfig().getApiUrl();
        String endpoint = base + "?select=id,ign,region,tiers,points&ign=eq." + safe + "&limit=1";
        HttpRequest request = HttpRequest.newBuilder(URI.create(endpoint))
                .header("apikey", AriseTierList.getManager().getConfig().getAnonKey())
                .header("Authorization", "Bearer " + AriseTierList.getManager().getConfig().getAnonKey())
                .header("Accept", "application/json")
                .GET().build();

        return client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> {
                    if (response.statusCode() / 100 != 2) {
                        throw new IllegalStateException("Supabase returned HTTP " + response.statusCode());
                    }
                    return parseRow(response.body(), ign);
                });
    }

    private static PlayerInfo parseRow(String body, String requestedIgn) {
        var array = AriseTierList.GSON.fromJson(body, com.google.gson.JsonArray.class);
        if (array == null || array.isEmpty()) throw new NoSuchElementException("Player not found: " + requestedIgn);
        JsonObject row = array.get(0).getAsJsonObject();
        String id = getString(row, "id", "");
        String ign = getString(row, "ign", requestedIgn);
        String region = getString(row, "region", "");
        int points = getInt(row, "points", 0);
        Map<String, Ranking> rankings = new LinkedHashMap<>();
        JsonElement tiers = row.get("tiers");
        if (tiers != null && !tiers.isJsonNull()) {
            JsonObject tierObj = tiers.isJsonObject() ? tiers.getAsJsonObject() : AriseTierList.GSON.fromJson(tiers.getAsString(), JsonObject.class);
            for (var entry : tierObj.entrySet()) {
                if (!entry.getValue().isJsonNull()) {
                    Ranking ranking = Ranking.fromString(entry.getValue().getAsString());
                    if (ranking != null) rankings.put(GameMode.normalize(entry.getKey()), ranking);
                }
            }
        }
        return new PlayerInfo(id, ign, rankings, region, points, 0, List.of(), false);
    }

    private static String getString(JsonObject o, String key, String fallback) {
        JsonElement e = o.get(key);
        return e == null || e.isJsonNull() ? fallback : e.getAsString();
    }
    private static int getInt(JsonObject o, String key, int fallback) {
        try { return o.has(key) && !o.get(key).isJsonNull() ? o.get(key).getAsInt() : fallback; }
        catch (Exception e) { return fallback; }
    }

    public int getRegionColor() { return REGION_COLORS.getOrDefault(region == null ? "" : region.toUpperCase(Locale.ROOT), 0xffffff); }

    public static Optional<NamedRanking> getHighestRanking(Map<String, Ranking> rankings) {
        return rankings.entrySet().stream().filter(e -> e.getKey() != null && e.getValue() != null)
                .min(Comparator.comparingInt(e -> e.getValue().comparableTier()))
                .map(e -> e.getValue().asNamed(TierCache.findModeOrUgly(e.getKey())));
    }

    public PointInfo getPointInfo() {
        if (points >= 400) return PointInfo.COMBAT_GRANDMASTER;
        if (points >= 250) return PointInfo.COMBAT_MASTER;
        if (points >= 100) return PointInfo.COMBAT_ACE;
        if (points >= 50) return PointInfo.COMBAT_SPECIALIST;
        if (points >= 20) return PointInfo.COMBAT_CADET;
        if (points >= 10) return PointInfo.COMBAT_NOVICE;
        if (points >= 1) return PointInfo.ROOKIE;
        return PointInfo.UNRANKED;
    }

    public List<NamedRanking> getSortedTiers() {
        List<NamedRanking> tiers = rankings.entrySet().stream()
                .map(e -> e.getValue().asNamed(TierCache.findModeOrUgly(e.getKey())))
                .toList();
        return tiers.stream().sorted(Comparator.comparing((NamedRanking a) -> a.ranking.retired)
                .thenComparingInt(a -> a.ranking.tier).thenComparingInt(a -> a.ranking.pos)).toList();
    }

    public enum PointInfo {
        COMBAT_GRANDMASTER("Combat Grandmaster", 0xE6C622, 0xFDE047),
        COMBAT_MASTER("Combat Master", 0xFBB03B, 0xFFD13A), COMBAT_ACE("Combat Ace", 0xCD285C, 0xD65474),
        COMBAT_SPECIALIST("Combat Specialist", 0xAD78D8, 0xC7A3E8), COMBAT_CADET("Combat Cadet", 0x9291D9, 0xADACE2),
        COMBAT_NOVICE("Combat Novice", 0x9291D9, 0xFFFFFF), ROOKIE("Rookie", 0x6C7178, 0x8B979C),
        UNRANKED("Unranked", 0xFFFFFF, 0xFFFFFF);
        private final String title; private final int color; private final int accentColor;
        PointInfo(String title, int color, int accentColor) { this.title = title; this.color = color; this.accentColor = accentColor; }
        public String getTitle() { return title; } public int getColor() { return color; } public int getAccentColor() { return accentColor; }
    }
}
