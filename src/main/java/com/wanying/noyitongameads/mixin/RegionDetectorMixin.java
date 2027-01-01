package com.wanying.noyitongameads.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Every injected widget of the ad mod first asks shouldShowAds(); answer "no" before the original code runs. */
@Mixin(targets = "moe.ytonidc.ytongame_hostingmenu.client.RegionDetector", remap = false)
public abstract class RegionDetectorMixin {
    @Inject(method = "shouldShowAds", at = @At("HEAD"), cancellable = true)
    private static void noyiton$neverShowAds(final CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(false);
    }
}
