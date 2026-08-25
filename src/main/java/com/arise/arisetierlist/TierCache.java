package com.arise.arisetierlist;

import com.arise.arisetierlist.model.GameMode;
import com.arise.arisetierlist.model.PlayerInfo;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

public final class TierCache {
    private static final Map<String, Optional<Map<String, PlayerInfo.Ranking>>> TIERS = new ConcurrentHashMap<>();
    public static void init() { TIERS.clear(); }
    public static List<GameMode> getGamemodes() {
        List<GameMode> out = new ArrayList<>();
        var c = AriseTierList.getManager().getConfig();
        if (c.isShowTierList()) out.addAll(GameMode.TIER_LISTS);
        if (c.isShowSubtiers()) out.addAll(GameMode.SUBTIERS);
        return out.isEmpty() ? List.of(GameMode.NONE) : out;
    }
    public static Optional<Map<String, PlayerInfo.Ranking>> getPlayerRankings(String ign) {
        String key = ign.toLowerCase(Locale.ROOT);
        Optional<Map<String, PlayerInfo.Ranking>> cached = TIERS.get(key);
        if (cached != null) return cached;
        PlayerInfo.search(AriseTierList.getClient(), ign).thenAccept(info -> TIERS.put(key, Optional.of(info.rankings())))
                .exceptionally(t -> { AriseTierList.getLogger().debug("Tier lookup failed for {}", ign, t); return null; });
        return Optional.empty();
    }
    public static CompletableFuture<PlayerInfo> searchPlayer(String query) {
        return PlayerInfo.search(AriseTierList.getClient(), query).thenApply(p -> {
            TIERS.put(query.toLowerCase(Locale.ROOT), Optional.of(p.rankings())); return p;
        });
    }
    public static void clearCache() { TIERS.clear(); }
    public static GameMode findNextMode(GameMode current) {
        List<GameMode> modes = getGamemodes();
        int i = modes.indexOf(current);
        return modes.get((i + 1 + modes.size()) % modes.size());
    }
    public static Optional<GameMode> findMode(String id) { return GameMode.find(id); }
    public static GameMode findModeOrUgly(String id) { return GameMode.find(id).orElseGet(() -> new GameMode(GameMode.normalize(id), id, GameMode.Section.TIER_LIST)); }
    private TierCache() {}
}
