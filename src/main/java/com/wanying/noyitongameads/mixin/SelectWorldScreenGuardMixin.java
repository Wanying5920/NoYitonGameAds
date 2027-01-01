package com.wanying.noyitongameads.mixin;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;

/** Guards the "选择世界" screen: cancels the merged {@code onInit} callback and removes any surviving ad button. */
@Mixin(value = SelectWorldScreen.class, priority = 500)
public abstract class SelectWorldScreenGuardMixin extends Screen {
    public SelectWorldScreenGuardMixin(final Component title) { super(title); }
    private static final String AD_BUTTON_TEXT = "联机开服";

    @Inject(method = "onInit", at = @At("HEAD"), cancellable = true, require = 0)
    private void noyiton$cancelAdButton(final CallbackInfo ci) {
        ci.cancel();
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void noyiton$stripAdButton(final CallbackInfo ci) {
        for (GuiEventListener listener : new ArrayList<>(this.children())) {
            if (listener instanceof Button button && AD_BUTTON_TEXT.equals(button.getMessage().getString())
                    || listener.getClass().getName().startsWith("moe.ytonidc.")) {
                this.removeWidget(listener);
            }
        }
    }
}
