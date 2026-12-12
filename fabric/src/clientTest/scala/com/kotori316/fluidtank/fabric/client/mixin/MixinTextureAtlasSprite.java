package com.kotori316.fluidtank.fabric.client.mixin;

import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TextureAtlasSprite.class)
public abstract class MixinTextureAtlasSprite {
    @Inject(method = "createAnimationState", at = @At("HEAD"), cancellable = true)
    private void createTicker(GpuBufferSlice uboSlice, int spriteUboSize, CallbackInfoReturnable<SpriteContents.AnimationState> cir) {
        cir.setReturnValue(null);
    }

    // Don't override isAnimated: in 26.4, forcing it to false makes the atlas upload the whole animation strip
    // into a single-frame texture (IllegalArgumentException: Dest texture is not large enough).
}
