package dev.znecby.stellar_evolution.recipe;

import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.fluid.FluidResource;

/** 流体原料 / 产物的公共视图。 */
public interface FluidIngredient {
    FluidResource resource();

    int amount();

    /** 给 JEI / 命令看的一格流体堆。 */
    default FluidStack stack() {
        return resource().toStack(amount());
    }
}
