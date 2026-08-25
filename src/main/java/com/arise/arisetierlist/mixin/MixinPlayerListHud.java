package com.arise.arisetierlist.mixin;

import com.arise.arisetierlist.AriseTierList;
import net.minecraft.client.gui.hud.PlayerListHud;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.text.Text;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;

@Mixin(PlayerListHud.class)
public class MixinPlayerListHud {
    @ModifyReturnValue(method = "getPlayerName", at = @At("RETURN"))
    @Nullable
    public Text prependTier(Text original, PlayerListEntry entry) {
        var config = AriseTierList.getManager().getConfig();
        if (!config.isEnabled() || !config.isPlayerList()) return original;
        return AriseTierList.appendTier(entry.getProfile().getName(), original);
    }
}
