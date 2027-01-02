package com.example.hotbarcycler.mixin;

import com.example.hotbarcycler.IconAlpha;
import net.minecraft.client.gui.render.GuiRenderer;

import net.minecraft.client.gui.render.state.ItemGuiElementRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(GuiRenderer.class)
abstract class ItemColorMixin {
    @ModifyConstant(method = "prepareItem", constant = @Constant(intValue = -1))
    private int hotbarcycler$opacity(int original, ItemGuiElementRenderState item, float u, float v, int x, int y) {
        return (Object)item instanceof IconAlpha alpha ? alpha.hotbarcycler$tint() : original;
    }
}
