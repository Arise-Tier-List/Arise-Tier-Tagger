package com.arise.arisetierlist.config;

import com.google.gson.internal.LinkedTreeMap;
import com.arise.arisetierlist.TierCache;
import com.arise.arisetierlist.model.GameMode;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import net.minecraft.util.TranslatableOption;

import java.io.Serializable;
import java.util.Optional;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class AriseTierListConfig implements Serializable {
    private boolean enabled = true;
    private String gameMode = "crystal";
    private boolean showTierList = true;
    private boolean showSubtiers = true;
    private boolean showRetired = true;
    private HighestMode highestMode = HighestMode.NOT_FOUND;
    private boolean showIcons = true;
    private boolean playerList = true;
    private int retiredColor = 0xa2d6ff;
    private LinkedTreeMap<String, Integer> tierColors = defaultColors();

    private String apiUrl = "https://zsdtlcyzhcfgcwqucdjd.supabase.co/rest/v1/players";
    private String anonKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6InpzZHRsY3l6aGNmZ2N3cXVjZGpkIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NzQ1NDY2MDYsImV4cCI6MjA5MDEyMjYwNn0.IgjMXn3NbVw5nt8CvrJksD4NTEr26nLGwdytUgWFLe0";

    public GameMode getGameMode() {
        Optional<GameMode> opt = TierCache.findMode(gameMode);
        if (opt.isPresent()) return opt.get();
        gameMode = "crystal";
        return GameMode.find("crystal").orElse(GameMode.NONE);
    }

    private static LinkedTreeMap<String, Integer> defaultColors() {
        LinkedTreeMap<String, Integer> colors = new LinkedTreeMap<>();
        colors.put("HT1", 0xe8ba3a); colors.put("LT1", 0xd5b355); colors.put("HT2", 0xc4d3e7);
        colors.put("LT2", 0xa0a7b2); colors.put("HT3", 0xf89f5a); colors.put("LT3", 0xc67b42);
        colors.put("HT4", 0x81749a); colors.put("LT4", 0x655b79); colors.put("HT5", 0x8f82a8); colors.put("LT5", 0x655b79);
        return colors;
    }

    @Getter @AllArgsConstructor
    public enum HighestMode implements TranslatableOption {
        NEVER(0, "arisetierlist.highest.never"), NOT_FOUND(1, "arisetierlist.highest.not_found"), ALWAYS(2, "arisetierlist.highest.always");
        private final int id; private final String translationKey;
    }
}
