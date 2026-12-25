package com.github.tofzcsgo.toffus.mixin;

import com.github.tofzcsgo.toffus.Config;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(net.minecraft.client.renderer.texture.TextureMap.class)
public class MixinAnimations {
    @Inject(method = "updateAnimations", at = @At("HEAD"), cancellable = true)
    private void turbo$hide(CallbackInfo ci) {
        if (Config.is("No Animations")) ci.cancel();
    }
}
