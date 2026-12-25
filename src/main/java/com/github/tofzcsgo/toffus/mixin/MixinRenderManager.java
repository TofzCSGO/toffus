package com.github.tofzcsgo.toffus.mixin;

import com.github.tofzcsgo.toffus.TurboEntities;
import net.minecraft.client.renderer.culling.ICamera;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RenderManager.class)
public class MixinRenderManager {
    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private void turbo$cull(Entity e, ICamera camera, double x, double y, double z,
                            CallbackInfoReturnable<Boolean> cir) {
        if (TurboEntities.skip(e)) cir.setReturnValue(false);
    }
}
