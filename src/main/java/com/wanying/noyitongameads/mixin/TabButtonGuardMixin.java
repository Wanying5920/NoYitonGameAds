package com.wanying.noyitongameads.mixin;

import net.minecraft.client.gui.components.TabButton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Cancels the ad mod's merged callbacks on tab buttons (forced selection + white outline). */
@Mixin(value = TabButton.class, priority = 500)
public abstract class TabButtonGuardMixin {
    @Inject(method = "onIsSelected", at = @At("HEAD"), cancellable = true, require = 0)
    private void noyiton$cancelAdSelection(final org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Boolean> cir) {
        cir.cancel();
    }

    @Inject(method = "onRenderWidget", at = @At("HEAD"), cancellable = true, require = 0)
    private void noyiton$cancelAdOutline(final CallbackInfo ci) {
        ci.cancel();
    }
}
