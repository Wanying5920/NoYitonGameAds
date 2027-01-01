package com.wanying.noyitongameads.mixin;

import com.wanying.noyitongameads.NoYitonGameAds;
import com.google.common.collect.ImmutableList;
import net.minecraft.client.gui.components.tabs.Tab;
import net.minecraft.client.gui.components.tabs.TabNavigationBar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/**
 * Guards the "创建新的世界" screen. Priority 500 < ad mod's 1000, so this is applied after the ad mod's
 * mixin and can (1) cancel its merged {@code onBuild} callback and (2) strip any surviving foreign tab
 * before the bar is laid out.
 */
@Mixin(value = TabNavigationBar.Builder.class, priority = 500)
public abstract class TabNavigationBarBuilderGuardMixin {
    @Mutable @Shadow @Final private ImmutableList<Tab> tabs;

    @Inject(method = "onBuild", at = @At("HEAD"), cancellable = true, require = 0)
    private void noyiton$cancelAdTab(final CallbackInfoReturnable<TabNavigationBar> cir) {
        cir.cancel();
    }

    @Inject(method = "build", at = @At("HEAD"))
    private void noyiton$stripAdTabs(final CallbackInfoReturnable<TabNavigationBar> cir) {
        List<Tab> kept = this.tabs.stream().filter(t -> !t.getClass().getName().startsWith(NoYitonGameAds.AD_PACKAGE)).toList();
        if (kept.size() != this.tabs.size()) {
            this.tabs = ImmutableList.copyOf(kept);
        }
    }
}
