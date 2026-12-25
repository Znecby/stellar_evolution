package dev.znecby.stellar_evolution.client;

import dev.znecby.stellar_evolution.StellarEvolution;
import dev.znecby.stellar_evolution.chip.ChipBlocks;
import dev.znecby.stellar_evolution.chip.ChipMachineKind;
import dev.znecby.stellar_evolution.chip.CutterPurity;
import dev.znecby.stellar_evolution.chip.ProcessRecipe;
import dev.znecby.stellar_evolution.recipe.data.ProcessRecipeData;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.helpers.IJeiHelpers;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.ItemLike;

/**
 * JEI 联动：把芯片线四台工艺机（电弧炉 / 切割机 / 蚀刻仪 / 装配机）的 {@code process} 配方
 * 各挂一个分类（催化剂 = 对应机器）。
 *
 * <p>配方由数据包提供（{@code recipe_data/process/*.json}）；JEI 与机器共用客户端快照
 * （{@link ProcessRecipeData#client()}）。切割机含 {@code coolant} 的配方按四档纯净度水
 * （超纯 / 去离子 / 蒸馏 / 原版水）<strong>展开成四条独立展示</strong>，产物数量与概率各自显示。
 */
@JeiPlugin
public final class ProcessJeiPlugin implements IModPlugin {
    private static final Map<ChipMachineKind, IRecipeType<ProcessDisplay>> TYPES =
            new EnumMap<>(ChipMachineKind.class);

    static {
        for (ChipMachineKind kind : ChipMachineKind.values()) {
            TYPES.put(kind, IRecipeType.create(StellarEvolution.MOD_ID, kind.id(), ProcessDisplay.class));
        }
    }

    static IRecipeType<ProcessDisplay> typeOf(ChipMachineKind kind) {
        return TYPES.get(kind);
    }

    static ItemLike machineItem(ChipMachineKind kind) {
        return switch (kind) {
            case ARC_FURNACE -> ChipBlocks.ARC_FURNACE_ITEM.get();
            case CUTTER -> ChipBlocks.CUTTER_ITEM.get();
            case ETCHER -> ChipBlocks.ETCHER_ITEM.get();
            case ASSEMBLER -> ChipBlocks.ASSEMBLER_ITEM.get();
        };
    }

    /** 读取客户端快照并按水质档位展开（切割机 coolant 配方 → 4 条，其余 1 条）。 */
    static List<ProcessDisplay> displayRecipes(ChipMachineKind kind) {
        List<ProcessDisplay> out = new ArrayList<>();
        for (ProcessRecipe recipe : ProcessRecipeData.client().recipes(kind)) {
            if (recipe instanceof ProcessRecipe.Cutter cutter && cutter.coolant() != null) {
                for (CutterPurity purity : CutterPurity.values()) {
                    out.add(new ProcessDisplay(recipe, purity));
                }
            } else {
                out.add(new ProcessDisplay(recipe, null));
            }
        }
        return out;
    }

    @Override
    public Identifier getPluginUid() {
        return Identifier.fromNamespaceAndPath(StellarEvolution.MOD_ID, "jei_process");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        IJeiHelpers helpers = registration.getJeiHelpers();
        for (ChipMachineKind kind : ChipMachineKind.values()) {
            List<ProcessDisplay> recipes = displayRecipes(kind);
            registration.addRecipeCategories(new RecipePanelCategory<>(
                    helpers,
                    typeOf(kind),
                    RecipeLayouts.PROCESS,
                    Component.translatable("jei.stellar_evolution." + kind.id()),
                    machineItem(kind),
                    RecipePanelCategory.heightFor(RecipeLayouts.PROCESS, recipes)));
        }
        StellarEvolution.LOGGER.info("JEI: registered {} chip process recipe categories",
                ChipMachineKind.values().length);
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        for (ChipMachineKind kind : ChipMachineKind.values()) {
            registration.addRecipes(typeOf(kind), displayRecipes(kind));
        }
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        for (ChipMachineKind kind : ChipMachineKind.values()) {
            registration.addCraftingStation(typeOf(kind), machineItem(kind));
        }
    }
}
