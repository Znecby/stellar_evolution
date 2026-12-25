package dev.znecby.stellar_evolution.client;

import dev.znecby.stellar_evolution.chip.CutterPurity;
import dev.znecby.stellar_evolution.chip.ProcessRecipe;
import org.jetbrains.annotations.Nullable;

/**
 * JEI 展示用的一条工艺机配方：切割机含 {@code coolant} 的配方按四档纯净度水展开成四条，
 * 其余配方 {@code purity == null}（一对一）。
 */
public record ProcessDisplay(ProcessRecipe recipe, @Nullable CutterPurity purity) {}
