package com.arise.arisetierlist.mixin;

import com.arise.arisetierlist.AriseTierList;
import net.minecraft.client.render.entity.DisplayEntityRenderer;
import net.minecraft.entity.decoration.DisplayEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(DisplayEntityRenderer.TextDisplayEntityRenderer.class)
public class MixinTextDisplayEntityRenderer {
    @ModifyVariable(method = "render", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private DisplayEntity.TextDisplayEntity.Data arise$appendTier(DisplayEntity.TextDisplayEntity.Data data, DisplayEntity.TextDisplayEntity entity) {
        if (!AriseTierList.getManager().getConfig().isEnabled()) return data;
        if (!(entity.getVehicle() instanceof PlayerEntity player)) return data;

        Text original = data.text();
        Text modified = AriseTierList.appendTier(player.getNameForScoreboard(), original);
        if (modified == original || modified.getString().equals(original.getString())) return data;

        return new DisplayEntity.TextDisplayEntity.Data(
                modified, data.lineWidth(), data.textOpacity(), data.backgroundColor(), data.flags());
    }
}
