package dev.znecby.stellar_evolution.chip;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

/** 电弧炉电极物品：携带温度上限 / 升温速率 / HP 需求属性，并在物品介绍中显示。 */
public class ElectrodeItem extends Item {
    private final ArcFurnaceElectrodes.Spec spec;

    public ElectrodeItem(Properties properties, ArcFurnaceElectrodes.Spec spec) {
        super(properties);
        this.spec = spec;
    }

    public ArcFurnaceElectrodes.Spec spec() {
        return spec;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.translatable("item.stellar_evolution.electrode.tooltip.temperature",
                format(spec.maxTemperature())).withStyle(ChatFormatting.GOLD));
        tooltip.accept(Component.translatable("item.stellar_evolution.electrode.tooltip.heat_rate",
                format(spec.heatRatePerTick())).withStyle(ChatFormatting.YELLOW));
        tooltip.accept(Component.translatable("item.stellar_evolution.electrode.tooltip.hp_demand",
                format(spec.hpDemand())).withStyle(ChatFormatting.AQUA));
        if (stack.isDamageableItem()) {
            tooltip.accept(Component.translatable("item.stellar_evolution.electrode.tooltip.durability",
                    stack.getMaxDamage() - stack.getDamageValue(), stack.getMaxDamage())
                    .withStyle(ChatFormatting.GRAY));
        } else {
            tooltip.accept(Component.translatable("item.stellar_evolution.electrode.tooltip.unbreakable")
                    .withStyle(ChatFormatting.GRAY));
        }
    }

    private static String format(double value) {
        return Math.abs(value - Math.rint(value)) < 1.0E-6D
                ? Long.toString(Math.round(value)) : Double.toString(value);
    }
}
