package com.example.hotbarcycler.mixin;

import com.example.hotbarcycler.IconAlpha;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.gui.render.GuiItemAtlas;
import net.minecraft.client.renderer.state.gui.GuiItemRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(GuiRenderer.class)
abstract class ItemColorMixin {
    @ModifyConstant(method = "submitBlitFromItemAtlas", constant = @Constant(intValue = -1))
    private int hotbarcycler$opacity(int original, GuiItemRenderState item, GuiItemAtlas.SlotView slot) {
        return (Object)item instanceof IconAlpha alpha ? alpha.hotbarcycler$tint() : original;
    }
}
