package com.arise.arisetierlist.config;

import com.arise.arisetierlist.AriseTierList;
import com.arise.arisetierlist.TierCache;
import com.arise.arisetierlist.tierlist.PlayerSearchScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.tab.Tab;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.option.SimpleOption;
import net.minecraft.text.Text;
import net.uku3lig.ukulib.config.option.*;
import net.uku3lig.ukulib.config.option.widget.ButtonTab;
import net.uku3lig.ukulib.config.screen.TabbedConfigScreen;

public class AriseConfigScreen extends TabbedConfigScreen<AriseTierListConfig> {
    public AriseConfigScreen(Screen parent) { super("Arise Tier List Config", parent, AriseTierList.getManager()); }

    @Override protected Tab[] getTabs(AriseTierListConfig config) { return new Tab[]{new MainTab(), new ColorsTab()}; }

    public class MainTab extends ButtonTab<AriseTierListConfig> {
        public MainTab() { super("arisetierlist.config", AriseConfigScreen.this.manager); }
        @Override protected WidgetCreator[] getWidgets(AriseTierListConfig config) {
            return new WidgetCreator[]{
                    CyclingOption.ofBoolean("arisetierlist.config.enabled", config.isEnabled(), config::setEnabled),
                    CyclingOption.ofBoolean("arisetierlist.config.tierlist", config.isShowTierList(), config::setShowTierList),
                    CyclingOption.ofBoolean("arisetierlist.config.subtiers", config.isShowSubtiers(), config::setShowSubtiers),
                    new CyclingOption<>("arisetierlist.config.gamemode", TierCache.getGamemodes(), config.getGameMode(), m -> config.setGameMode(m.id()), m -> m.asStyled(false), m -> m.isNone() ? Tooltip.of(Text.literal("Enable Tier List or Subtiers first.")) : null),
                    CyclingOption.ofBoolean("arisetierlist.config.retired", config.isShowRetired(), config::setShowRetired),
                    CyclingOption.ofTranslatableEnum("arisetierlist.config.highest", AriseTierListConfig.HighestMode.class, config.getHighestMode(), config::setHighestMode, SimpleOption.constantTooltip(Text.translatable("arisetierlist.highest.desc"))),
                    CyclingOption.ofBoolean("arisetierlist.config.icons", config.isShowIcons(), config::setShowIcons),
                    CyclingOption.ofBoolean("arisetierlist.config.playerList", config.isPlayerList(), config::setPlayerList),
                    new SimpleButton("arisetierlist.clear", b -> TierCache.clearCache()),
                    new ScreenOpenButton("arisetierlist.config.search", PlayerSearchScreen::new)
            };
        }
    }

    public class ColorsTab extends ButtonTab<AriseTierListConfig> {
        public ColorsTab() { super("arisetierlist.colors", AriseConfigScreen.this.manager); }
        @Override protected WidgetCreator[] getWidgets(AriseTierListConfig config) {
            java.util.List<ColorOption> tiers = config.getTierColors().entrySet().stream()
                    .sorted(java.util.Comparator.comparing(e -> e.getKey()))
                    .map(e -> new ColorOption(e.getKey(), e.getValue(), val -> config.getTierColors().put(e.getKey(), val)))
                    .collect(java.util.stream.Collectors.toList());
            tiers.add(new ColorOption("arisetierlist.colors.retired", config.getRetiredColor(), config::setRetiredColor));
            return tiers.toArray(WidgetCreator[]::new);
        }
    }
}
