package com.github.tofzcsgo.toffus.mixin;

import com.github.tofzcsgo.toffus.Config;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(net.minecraft.client.renderer.EntityRenderer.class)
public class MixinWeather {
    @Inject(method = {"renderRainSnow", "addRainParticles"}, at = @At("HEAD"), cancellable = true)
    private void turbo$hide(CallbackInfo ci) {
        if (Config.is("No Weather")) ci.cancel();
    }
}
