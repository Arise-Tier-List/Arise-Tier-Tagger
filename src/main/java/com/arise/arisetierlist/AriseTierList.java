package com.arise.arisetierlist;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.arise.arisetierlist.config.AriseTierListConfig;
import com.arise.arisetierlist.model.GameMode;
import com.arise.arisetierlist.model.PlayerInfo;
import com.mojang.brigadier.context.CommandContext;
import lombok.Getter;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.uku3lig.ukulib.config.ConfigManager;
import net.uku3lig.ukulib.utils.Ukutils;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;
import static com.mojang.brigadier.arguments.StringArgumentType.word;

public class AriseTierList implements ModInitializer {
    public static final String MOD_ID = "arisetierlist";
    public static final Gson GSON = new GsonBuilder().create();
    @Getter private static final ConfigManager<AriseTierListConfig> manager = ConfigManager.createDefault(AriseTierListConfig.class, MOD_ID);
    @Getter private static final Logger logger = LoggerFactory.getLogger(AriseTierList.class);
    @Getter private static final java.net.http.HttpClient client = java.net.http.HttpClient.newHttpClient();
    @Getter private static final AtomicBoolean isObsolete = new AtomicBoolean(false);

    @Override public void onInitialize() {
        TierCache.init();
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registry) -> dispatcher.register(
                literal("arisetierlist").then(argument("player", word()).executes(AriseTierList::displayTierInfo))));

        Ukutils.registerKeybinding(new KeyBinding("arisetierlist.keybind.gamemode", GLFW.GLFW_KEY_UNKNOWN, "arisetierlist.name"), mc -> {
            GameMode next = TierCache.findNextMode(manager.getConfig().getGameMode());
            manager.getConfig().setGameMode(next.id());
            manager.saveConfig();
            if (mc.player != null) mc.player.sendMessage(Text.literal("Displayed: ").append(next.asStyled(false)), true);
        });
    }

    public static Text appendTier(String ign, Text text) {
        if (ign == null || ign.isBlank()) return text;
        Optional<PlayerInfo.NamedRanking> selected = getPlayerTier(ign);
        if (selected.isEmpty()) return text;
        GameMode mode = selected.get().mode();
        MutableText tier = getRankingText(selected.get().ranking(), false);
        if (manager.getConfig().isShowIcons() && mode != null && mode.icon().isPresent()) tier = Text.literal(mode.icon().get().toString()).append(tier);
        return tier.append(Text.literal(" | ").formatted(Formatting.GRAY)).append(text);
    }

    public static Optional<PlayerInfo.NamedRanking> getPlayerTier(String ign) {
        var config = manager.getConfig();
        var rankings = TierCache.getPlayerRankings(ign);
        if (rankings.isEmpty()) return Optional.empty();
        GameMode mode = config.getGameMode();
        Map<String, PlayerInfo.Ranking> map = rankings.get();
        PlayerInfo.Ranking ranking = map.get(mode.id());
        Optional<PlayerInfo.NamedRanking> highest = getHighestEnabled(map);
        if (ranking == null || !isEnabled(mode)) {
            return config.getHighestMode() != AriseTierListConfig.HighestMode.NEVER ? highest : Optional.empty();
        }
        if (config.getHighestMode() == AriseTierListConfig.HighestMode.ALWAYS) return highest;
        return Optional.of(ranking.asNamed(mode));
    }

    private static boolean isEnabled(GameMode mode) {
        return mode != null && ((mode.isTierList() && manager.getConfig().isShowTierList()) || (mode.isSubtier() && manager.getConfig().isShowSubtiers()));
    }

    private static Optional<PlayerInfo.NamedRanking> getHighestEnabled(Map<String, PlayerInfo.Ranking> rankings) {
        return rankings.entrySet().stream()
                .filter(e -> GameMode.find(e.getKey()).map(AriseTierList::isEnabled).orElse(false))
                .min(java.util.Comparator.comparingInt(e -> e.getValue().comparableTier()))
                .map(e -> e.getValue().asNamed(TierCache.findModeOrUgly(e.getKey())));
    }

    private static MutableText getTierText(int tier, int pos, boolean retired) {
        String text = (retired ? "R" : "") + (pos == 0 ? "H" : "L") + "T" + tier;
        return Text.literal(text).styled(s -> s.withColor(getTierColor(text)));
    }

    public static MutableText getRankingText(PlayerInfo.Ranking ranking, boolean showPeak) {
        if (ranking.retired() && ranking.peakTier() != null && ranking.peakPos() != null) return getTierText(ranking.peakTier(), ranking.peakPos(), true);
        MutableText tier = getTierText(ranking.tier(), ranking.pos(), false);
        if (showPeak && ranking.comparablePeak() < ranking.comparableTier()) {
            tier.append(Text.literal(" (peak: ").formatted(Formatting.GRAY)).append(getTierText(ranking.peakTier(), ranking.peakPos(), false)).append(Text.literal(")").formatted(Formatting.GRAY));
        }
        return tier;
    }

    private static int displayTierInfo(CommandContext<FabricClientCommandSource> ctx) {
        String ign = ctx.getArgument("player", String.class);
        ctx.getSource().sendFeedback(Text.literal("[Arise] Searching " + ign + "..."));
        TierCache.searchPlayer(ign).thenAccept(p -> MinecraftClient.getInstance().execute(() -> ctx.getSource().sendFeedback(printPlayerInfo(p))))
                .exceptionally(t -> { MinecraftClient.getInstance().execute(() -> ctx.getSource().sendError(Text.literal("Could not find player " + ign))); return null; });
        return 0;
    }

    private static Text printPlayerInfo(PlayerInfo info) {
        if (info.rankings().isEmpty()) return Text.literal(info.name() + " does not have any tiers.");
        MutableText text = Text.empty().append("=== Arise Tier List: " + info.name() + " ===");
        info.getSortedTiers().forEach(n -> {
            if (n.mode() != null && isEnabled(n.mode())) text.append(Text.literal("\n").append(n.mode().asStyled(true)).append(": ").append(getRankingText(n.ranking(), true)));
        });
        return text;
    }

    public static int getTierColor(String tier) {
        if (tier.startsWith("R")) return manager.getConfig().getRetiredColor();
        return manager.getConfig().getTierColors().getOrDefault(tier, 0xD3D3D3);
    }
}
