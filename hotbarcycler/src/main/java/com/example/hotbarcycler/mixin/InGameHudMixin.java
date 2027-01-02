package com.example.hotbarcycler.mixin;

import com.example.hotbarcycler.HotbarCyclerClient;
import com.example.hotbarcycler.HudPart;
import com.example.hotbarcycler.Gear;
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
        if (HotbarCyclerClient.isRowIndicatorVisible()) {
            var box = HudPart.ROW.box(cfg,sw,sh);
            if (cfg.docked() && !client.player.getOffHandStack().isEmpty()) {
                boolean left = client.player.getMainArm() == net.minecraft.util.Arm.RIGHT;
                if (left == (cfg.rowDock == HotbarCyclerConfig.Dock.LEFT)) {
                    int x = box.x() + (left ? -29 : 29);
                    box = new HudPart.Box(Math.max(0,Math.min(x,sw-box.w())),box.y(),box.w(),box.h(),1,1);
                }
            }
            HudRenderer.draw(ctx,client,cfg,HudPart.ROW,box,false);
        }
        if (HotbarCyclerClient.isInventoryOverlayVisible()) {
            HudRenderer.draw(ctx,client,cfg,HudPart.INVENTORY,HudPart.INVENTORY.box(cfg,sw,sh),false);
            if (cfg.equipment) for (Gear gear : Gear.values()) if (gear.position(cfg)!=null)
                HudRenderer.drawGear(ctx,client,cfg,gear,gear.box(cfg,sw,sh),false,-1,-1);
        }
    }
}
