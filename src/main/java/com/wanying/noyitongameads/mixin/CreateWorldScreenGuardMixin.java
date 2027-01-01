package com.wanying.noyitongameads.mixin;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Guards the "创建新的世界" screen: cancels the ad mod's merged callbacks and restores the create-button label. */
@Mixin(value = CreateWorldScreen.class, priority = 500)
public abstract class CreateWorldScreenGuardMixin {
    private static final String HIJACKED_TEXT = "订阅服务器";

    @Inject(method = "onInit", at = @At("HEAD"), cancellable = true, require = 0)
    private void noyiton$cancelAdInit(final CallbackInfo ci) {
        ci.cancel();
    }

    @Inject(method = "onRender", at = @At("HEAD"), cancellable = true, require = 0)
    private void noyiton$cancelAdRender(final CallbackInfo ci) {
        ci.cancel();
    }

    /** If the ad mod relabelled the bottom button, put the vanilla label back. */
    @Inject(method = "render", at = @At("TAIL"))
    private void noyiton$restoreCreateButton(final CallbackInfo ci) {
        Screen self = (Screen) (Object) this;
        for (GuiEventListener listener : self.children()) {
            if (listener instanceof Button button && HIJACKED_TEXT.equals(button.getMessage().getString())) {
                button.setMessage(Component.translatable("createWorld.create"));
            }
        }
    }
}
