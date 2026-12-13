package dev.znecby.stellar_evolution.petro;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.IntProviders;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.material.Fluid;

/**
 * 地下流体泉配置：流体种类、球体直径、地表偏移与喷发概率。
 *
 * <p>{@code size} 是球体直径（1–64），{@code surface_offset} 是喷泉柱高出地表的高度，
 * {@code sprout_chance} 是原点向上喷发的概率。
 */
public record FluidSproutConfiguration(Fluid fluid, IntProvider size, IntProvider surfaceOffset, float sproutChance)
        implements FeatureConfiguration {
    public static final Codec<FluidSproutConfiguration> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BuiltInRegistries.FLUID.byNameCodec().fieldOf("fluid").forGetter(FluidSproutConfiguration::fluid),
            IntProviders.codec(1, 64).fieldOf("size").forGetter(FluidSproutConfiguration::size),
            IntProviders.codec(0, 24).fieldOf("surface_offset").forGetter(FluidSproutConfiguration::surfaceOffset),
            Codec.FLOAT.fieldOf("sprout_chance").forGetter(FluidSproutConfiguration::sproutChance)
    ).apply(instance, FluidSproutConfiguration::new));
}
