package com.arise.arisetierlist.tierlist;

import com.arise.arisetierlist.TierCache;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextWidget;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import net.minecraft.screen.ScreenTexts;
import net.uku3lig.ukulib.config.option.widget.TextInputWidget;
import net.uku3lig.ukulib.config.screen.CloseableScreen;
import net.uku3lig.ukulib.utils.Ukutils;

public class PlayerSearchScreen extends CloseableScreen {
    private TextInputWidget textField;
    private ButtonWidget searchButton;
    private boolean searching;

    public PlayerSearchScreen(Screen parent) { super("Arise Player Search", parent); }

    @Override protected void init() {
        this.textField = this.addSelectableChild(new TextInputWidget(this.width / 2 - 100, 90, 200, 20, "", s -> {}, "IGN", s -> s.matches("[a-zA-Z0-9_\\-]+"), 32));
        this.searchButton = this.addDrawableChild(ButtonWidget.builder(Text.literal("Search"), b -> loadAndShowProfile())
                .dimensions(this.width / 2 - 100, 120, 200, 20).build());
        this.addDrawableChild(ButtonWidget.builder(ScreenTexts.CANCEL, b -> close()).dimensions(this.width / 2 - 100, 145, 200, 20).build());
        this.setInitialFocus(this.textField);
    }

    @Override public void tick() {
        super.tick();
        searchButton.active = textField.isValid() && !searching;
    }

    private void loadAndShowProfile() {
        String username = textField.getText();
        searching = true;
        searchButton.setMessage(Text.literal("Loading..."));
        TierCache.searchPlayer(username).thenAccept(info -> MinecraftClient.getInstance().execute(() -> {
            MinecraftClient.getInstance().setScreen(new PlayerInfoScreen(this, info, null));
        })).exceptionally(t -> {
            MinecraftClient.getInstance().execute(() -> Ukutils.sendToast(Text.literal("Unknown player"), null));
            return null;
        }).whenComplete((v, t) -> MinecraftClient.getInstance().execute(() -> {
            searching = false;
            if (searchButton != null) searchButton.setMessage(Text.literal("Search"));
        }));
    }

    @Override public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 20, 0xFFFFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("Search by IGN (cracked/offline players supported)"), this.width / 2, 55, 0xFFAAAAAA);
        textField.render(context, mouseX, mouseY, delta);
    }
}
