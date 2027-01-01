package com.wanying.noyitongameads.mixin;

import com.wanying.noyitongameads.NoYitonGameAds;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.multiplayer.ServerSelectionList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;

/** Guards the multiplayer screen: cancels the merged {@code addAdEntry} callback and removes any surviving ad row. */
@Mixin(value = ServerSelectionList.class, priority = 500)
public abstract class ServerSelectionListGuardMixin extends ObjectSelectionList<ServerSelectionList.Entry> {
    public ServerSelectionListGuardMixin(final Minecraft mc, final int w, final int h, final int top, final int bottom, final int ih) { super(mc, w, h, top, bottom, ih); }
    @Inject(method = "addAdEntry", at = @At("HEAD"), cancellable = true, require = 0)
    private void noyiton$cancelAdEntry(final CallbackInfo ci) {
        ci.cancel();
    }

    @Inject(method = "refreshEntries", at = @At("TAIL"))
    private void noyiton$stripAdEntries(final CallbackInfo ci) {
        for (GuiEventListener listener : new ArrayList<>(this.children())) {
            if (listener.getClass().getName().startsWith(NoYitonGameAds.AD_PACKAGE)
                    && listener instanceof ServerSelectionList.Entry entry) {
                this.removeEntry(entry);
            }
        }
    }
}
