package com.kotori316.fluidtank.neoforge.render;

import com.kotori316.fluidtank.contents.GenericAmount;
import com.kotori316.fluidtank.fluids.FluidLike;
import com.kotori316.fluidtank.fluids.VanillaFluid;
import com.kotori316.fluidtank.fluids.VanillaPotion;

final class JavaHelper {
    static int getLightLevel(GenericAmount<FluidLike> amount) {
        if (amount.content() instanceof VanillaFluid vanillaFluid) {
            return vanillaFluid.fluid().getLightEmission();
        } else if (amount.content() instanceof VanillaPotion) {
            return 0;
        } else {
            throw new AssertionError();
        }
    }
}
