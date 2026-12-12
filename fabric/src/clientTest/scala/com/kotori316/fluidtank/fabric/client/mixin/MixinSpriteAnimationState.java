package com.kotori316.fluidtank.fabric.client.mixin;

import net.minecraft.client.renderer.texture.SpriteContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/// Stop texture animation to make screenshots deterministic (VRT compares them pixel by pixel).
///
/// Don't remove the animation state itself (e.g. by returning null from {@code TextureAtlasSprite#createAnimationState})
/// nor override {@code isAnimated}. In 26.4 animated sprites are drawn into the atlas through the animation state,
/// and forcing {@code isAnimated} to false breaks the atlas upload.
/// Cancelling {@code tick} keeps frame 0, which is drawn once because the state is initially dirty.
@Mixin(SpriteContents.AnimationState.class)
public abstract class MixinSpriteAnimationState {
    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void stopAnimation(CallbackInfo ci) {
        ci.cancel();
    }
}
