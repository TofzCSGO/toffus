package com.example.mixin;

import com.example.Config;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(net.minecraft.client.renderer.entity.layers.LayerArrow.class)
public class MixinLayerArrow {
    @Inject(method = "doRenderLayer", at = @At("HEAD"), cancellable = true)
    private void turbo$hide(CallbackInfo ci) {
        if (Config.is("Hide Stuck Arrows")) ci.cancel();
    }
}
