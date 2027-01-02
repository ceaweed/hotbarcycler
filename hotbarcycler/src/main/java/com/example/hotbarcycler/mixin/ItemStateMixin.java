package com.example.hotbarcycler.mixin;

import com.example.hotbarcycler.IconAlpha;
import net.minecraft.client.gui.render.state.ItemGuiElementRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemGuiElementRenderState.class)
abstract class ItemStateMixin implements IconAlpha {
    @Unique private int hotbarcycler$color;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void hotbarcycler$capture(CallbackInfo ci) {
        Integer tint = IconAlpha.CURRENT.get();
        hotbarcycler$color = tint == null ? -1 : tint;
    }

    public int hotbarcycler$tint() { return hotbarcycler$color; }
}
