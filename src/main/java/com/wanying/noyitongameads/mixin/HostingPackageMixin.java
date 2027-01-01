package com.wanying.noyitongameads.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

/** Cuts the ad mod off from its data source: no network request, no package cache. */
@Mixin(targets = "moe.ytonidc.ytongame_hostingmenu.client.HostingPackage", remap = false)
public abstract class HostingPackageMixin {
    /** The only outbound request (GET https://cdn.bbsmc.net/ytonidc/hosting_packages.json) never starts. */
    @Inject(method = "loadAsync", at = @At("HEAD"), cancellable = true)
    private static void noyiton$cancelLoadAsync(final CallbackInfo ci) {
        ci.cancel();
    }

    /** Belt and braces: even if something calls loadFromRemote directly, it reports failure. */
    @Inject(method = "loadFromRemote", at = @At("HEAD"), cancellable = true)
    private static void noyiton$blockRemoteFetch(final CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(false);
    }

    /** Belt and braces: a fetched or bundled package list is never parsed into memory. */
    @Inject(method = "loadFromStream", at = @At("HEAD"), cancellable = true)
    private static void noyiton$discardStream(final CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(false);
    }

    /** Empty the in-memory cache so nothing can be rendered even if a view survives. */
    @Inject(method = "getAllPackages", at = @At("HEAD"), cancellable = true)
    private static void noyiton$emptyCache(final CallbackInfoReturnable<List<Object>> cir) {
        cir.setReturnValue(new ArrayList<>());
    }

    @Inject(method = "isLoaded", at = @At("HEAD"), cancellable = true)
    private static void noyiton$markLoaded(final CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(true);
    }
}
