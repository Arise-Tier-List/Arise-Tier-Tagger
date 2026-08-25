package com.arise.arisetierlist.mixin;

import com.arise.arisetierlist.AriseTierList;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PlayerEntity.class)
public class MixinPlayerEntity {
    @ModifyReturnValue(method = "getDisplayName", at = @At("RETURN"))
    public Text prependTier(Text original) {
        if (!AriseTierList.getManager().getConfig().isEnabled()) return original;
        PlayerEntity self = (PlayerEntity) (Object) this;
        return AriseTierList.appendTier(self.getNameForScoreboard(), original);
    }
}
