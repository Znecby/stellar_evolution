package dev.znecby.stellar_evolution.machine;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import org.jetbrains.annotations.Nullable;

/**
 * 材料加工机械的一条<strong>运行时配方</strong>（输入 → 产物，数量已含在 {@link ItemStack} 里）——
 * 既是机器匹配的行，也是 <strong>JEI 摆表</strong>的形状：配方真值在数据包（{@code recipe_data/machine/*.json}），
 * 这里只是把它们翻成 JEI 认的形状，于是「机器真跑的」与「JEI 显示的」永远一致。
 *
 * @param mold           压模机必需的模具；其它机器为 {@link ItemStack#EMPTY}
 * @param inputTag        输入按物品标签匹配时的标签；{@code null} = 单物品输入
 * @param note            配方附注（例如「不同来源产量不同」）；{@code null} = 无
 * @param requiredFluids  造石机需要的相邻流体源方块类型（1–2 种，不消耗）；其它机器为空表
 */
public record MachineRecipe(ItemStack input, ItemStack output, ItemStack mold,
                            @Nullable TagKey<Item> inputTag, @Nullable Component note,
                            List<Fluid> requiredFluids) {
    public MachineRecipe {
        requiredFluids = List.copyOf(requiredFluids);
    }

    /** 不需要模具 / 标签 / 附注 / 流体的配方。 */
    public MachineRecipe(ItemStack input, ItemStack output) {
        this(input, output, ItemStack.EMPTY, null, null, List.of());
    }

    /** 需要模具、但输入不是标签的配方。 */
    public MachineRecipe(ItemStack input, ItemStack output, ItemStack mold) {
        this(input, output, mold, null, null, List.of());
    }
}
