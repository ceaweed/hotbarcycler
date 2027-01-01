package com.example.hotbarcycler.mixin;

import com.example.hotbarcycler.HotbarCyclerClient;
import com.example.hotbarcycler.HudPart;
import com.example.hotbarcycler.HudRenderer;
import com.example.hotbarcycler.HotbarCyclerConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public abstract class InGameHudMixin {
    @Inject(method = "renderHotbar", at = @At("TAIL"))
    private void hotbarcycler$onTail(DrawContext ctx,
                                     RenderTickCounter tickCounter,
                                     CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.currentScreen != null) return;

        int sw = client.getWindow().getScaledWidth();
        int sh = client.getWindow().getScaledHeight();
        HotbarCyclerConfig cfg = HotbarCyclerConfig.get();
        if (HotbarCyclerClient.wheelOpen()) { HudRenderer.wheel(ctx, client, sw, sh); return; }
        if (HotbarCyclerClient.isColumnPreviewVisible())
            HudRenderer.draw(ctx, client, cfg, HudPart.COLUMN, HudPart.COLUMN.box(cfg, sw, sh), false);
        if (HotbarCyclerClient.isRowIndicatorVisible())
            HudRenderer.draw(ctx, client, cfg, HudPart.ROW, HudPart.ROW.box(cfg, sw, sh), false);
        if (HotbarCyclerClient.isInventoryOverlayVisible())
            HudRenderer.draw(ctx, client, cfg, HudPart.INVENTORY, HudPart.INVENTORY.box(cfg, sw, sh), false);
    }
}
