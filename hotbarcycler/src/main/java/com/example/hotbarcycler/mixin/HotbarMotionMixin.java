package com.example.hotbarcycler.mixin;

import com.example.hotbarcycler.HotbarCyclerClient;
import com.example.hotbarcycler.HotbarCyclerConfig;
import com.example.hotbarcycler.HudRenderer;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(InGameHud.class)
abstract class HotbarMotionMixin {
    // Only the first call site is inside the nine-slot loop. Offhand stays stationary.
    @WrapOperation(method="renderHotbar", at=@At(value="INVOKE", ordinal=0,
            target="Lnet/minecraft/client/gui/hud/InGameHud;renderHotbarItem(Lnet/minecraft/client/gui/DrawContext;IILnet/minecraft/client/render/RenderTickCounter;Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/item/ItemStack;I)V"))
    private void hotbarcycler$items(InGameHud hud, DrawContext g, int x, int y,
            net.minecraft.client.render.RenderTickCounter tick, net.minecraft.entity.player.PlayerEntity player, ItemStack stack, int seed, Operation<Void> original) {
        var c=HotbarCyclerConfig.get();
        int column=(x-g.getScaledWindowWidth()/2+88)/20;
        int delta=c.slideHotbar ? HotbarCyclerClient.slide.incoming(column,HotbarCyclerClient.now(),c.slideMs) : 0;
        if (delta == 0) {
            original.call(hud,g,x,y,tick, player,stack,seed);
            return;
        }
        ItemStack previous=HotbarCyclerClient.outgoing(column);
        g.enableScissor(x-2,y-2,x+18,y+18);
        try {
            if (previous != null && !previous.isEmpty())
                original.call(hud,g,x,y+delta-Integer.signum(delta)*20,tick, player,previous,seed);
            original.call(hud,g,x,y+delta,tick, player,stack,seed);
        } finally { g.disableScissor(); }
    }

    @WrapOperation(method="renderHotbar", at=@At(value="INVOKE",
            target="Lnet/minecraft/client/gui/DrawContext;drawGuiTexture(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/util/Identifier;IIII)V"))
    private void hotbarcycler$frame(DrawContext g, com.mojang.blaze3d.pipeline.RenderPipeline pipeline, net.minecraft.util.Identifier sprite,
            int x, int y, int w, int h, Operation<Void> original) {
        var bar = HotbarCyclerConfig.get().hotbar;
        if (bar != HotbarCyclerConfig.Bar.VANILLA) {
            boolean dark = bar == HotbarCyclerConfig.Bar.DARK;
            if (w==182 && h==22 && sprite.toString().equals("minecraft:hud/hotbar")) {
                for (int i=0;i<9;i++) HudRenderer.bevelFrame(g,dark,x+20*i,y,22,22,false,1);
                return;
            }
            if (w==24 && h==23 && sprite.toString().equals("minecraft:hud/hotbar_selection")) {
                HudRenderer.bevelFrame(g,dark,x,y,w,h,true,1);
                return;
            }
        }
        original.call(g,pipeline,sprite,x,y,w,h);
    }
}
