package com.arise.arisetierlist.mixin;

import com.arise.arisetierlist.AriseTierList;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.DisplayEntityRenderer;
import net.minecraft.client.render.entity.state.TextDisplayEntityRenderState;
import net.minecraft.entity.decoration.DisplayEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.MutableText;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(DisplayEntityRenderer.TextDisplayEntityRenderer.class)
public class MixinTextDisplayEntityRenderer {
    @Inject(method = "updateRenderState(Lnet/minecraft/entity/decoration/DisplayEntity$TextDisplayEntity;Lnet/minecraft/client/render/entity/state/TextDisplayEntityRenderState;F)V",
            at = @At("RETURN"))
    private void addTier(DisplayEntity.TextDisplayEntity entity, TextDisplayEntityRenderState renderState, float f, CallbackInfo ci) {
        if (!AriseTierList.getManager().getConfig().isEnabled()) return;
        if (renderState.textLines == null) return;
        if (!(entity.getVehicle() instanceof PlayerEntity player)) return;

        List<DisplayEntity.TextDisplayEntity.TextLine> lines = renderState.textLines.lines();
        for (int i = 0; i < lines.size(); i++) {
            final DisplayEntity.TextDisplayEntity.TextLine line = lines.get(i);
            final Text lineText = getStyledText(line.contents());
            final String lineString = lineText.getString();
            if (lineString.isBlank() || !lineString.contains(player.getNameForScoreboard())) continue;

            final Text modified = AriseTierList.appendTier(player.getNameForScoreboard(), lineText);
            if (modified == lineText) return;

            final OrderedText modifiedSeq = modified.asOrderedText();
            final int newLineWidth = MinecraftClient.getInstance().textRenderer.getWidth(modified);

            final List<DisplayEntity.TextDisplayEntity.TextLine> newLines = new ArrayList<>(lines);
            newLines.set(i, new DisplayEntity.TextDisplayEntity.TextLine(modifiedSeq, newLineWidth));

            final int newMaxWidth = newLines.stream()
                    .mapToInt(DisplayEntity.TextDisplayEntity.TextLine::width)
                    .max().orElse(renderState.textLines.width());

            renderState.textLines = new DisplayEntity.TextDisplayEntity.TextLines(newLines, newMaxWidth);
            return;
        }
    }

    @Unique
    private static Text getStyledText(OrderedText text) {
        MutableText builder = Text.empty();
        text.accept((index, style, codePoint) -> {
            builder.append(Text.literal(Character.toString(codePoint)).setStyle(style));
            return true;
        });
        return builder;
    }
}
