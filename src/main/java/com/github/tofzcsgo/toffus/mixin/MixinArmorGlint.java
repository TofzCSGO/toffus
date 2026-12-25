package com.github.tofzcsgo.toffus.mixin;

import com.github.tofzcsgo.toffus.Config;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(net.minecraft.client.renderer.entity.layers.LayerArmorBase.class)
public class MixinArmorGlint {
    @Inject(method = "renderGlint", at = @At("HEAD"), cancellable = true)
    private void turbo$hide(CallbackInfo ci) {
        if (Config.is("No Glint")) ci.cancel();
    }
}
