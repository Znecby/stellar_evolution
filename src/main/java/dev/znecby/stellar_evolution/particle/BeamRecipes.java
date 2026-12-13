package dev.znecby.stellar_evolution.particle;

import dev.znecby.stellar_evolution.fission.FissionMachineKind;
import dev.znecby.stellar_evolution.recipe.RecipeTable;
import dev.znecby.stellar_evolution.recipe.data.BeamRecipeData;
import dev.znecby.stellar_evolution.stream.StreamType;
import java.util.List;
import net.minecraft.world.item.Item;

/**
 * 束流机器配方入口（P5 起<strong>数据包驱动</strong>，代码表已删除）。
 *
 * <p>每条配方自带：
 * <ul>
 *   <li><strong>束流需求列表</strong> {@link StreamDemand}：辐照仓只有一路；对撞机要求<strong>两路同时供能</strong>
 *       （束-束对撞，游戏上的核心差异）；</li>
 *   <li>可选的<strong>输出流</strong> {@link #outputStream()}：对撞机在运行时会往外<strong>喷出 μ 子流</strong>
 *       （次级粒子），由 {@code StreamEndpoint} 侧输出。</li>
 * </ul>
 *
 * <p>JSON 在 {@code data/stellar_evolution/recipe_data/beam/*.json}；机器按「接了哪些管」得到可用流集合，
 * 再按<strong>表序（priority）</strong>挑第一条「输入够 + 所有需求流都接着」的配方并粘住它
 * （见 {@link BeamMachineBlockEntity}）。
 */
public final class BeamRecipes {
    /** 一路束流需求。 */
    public record StreamDemand(StreamType type, double demand, double required) {}

    /**
     * 一条束流配方。
     *
     * @param machine      承载它的机种
     * @param demands      需要的粒子流（1 路 = 普通辐照；2 路 = 对撞）
     * @param input        靶料（物品；null = 这条配方只吃流体）
     * @param inputCount   一次结算消耗几个
     * @param outputs      物品产物
     * @param fluidInputs  流体输入（无物品靶料的配方用，例如氘代溶剂 / 无菌培养基）
     * @param fluidOutputs 流体产物
     * @param outputStream 运行时的输出流类型（null = 不输出）
     * @param outputRate   输出流速率（单位/t）
     */
    public record Recipe(String id, FissionMachineKind machine, List<StreamDemand> demands,
                         Item input, int inputCount, List<Output> outputs, List<FluidInput> fluidInputs,
                         List<FluidOutput> fluidOutputs,
                         StreamType outputStream, double outputRate, int minRingLevel) {
        /** 旧写法（无流体输入）的兼容构造：绝大多数配方只吃物品靶料。 */
        public Recipe(String id, FissionMachineKind machine, List<StreamDemand> demands,
                      Item input, int inputCount, List<Output> outputs, List<FluidOutput> fluidOutputs,
                      StreamType outputStream, double outputRate) {
            this(id, machine, demands, input, inputCount, outputs, List.of(), fluidOutputs,
                    outputStream, outputRate, 0);
        }
    }

    /** 一条物品产物。 */
    public record Output(Item item, int count) {}

    /** 一条流体输入。 */
    public record FluidInput(net.minecraft.world.level.material.Fluid fluid, int amount) {}

    /** 一条流体产物。 */
    public record FluidOutput(net.minecraft.world.level.material.Fluid fluid, int amount) {}

    /** 全部配方（服务端机器 / 命令用；<strong>表序即优先级</strong>）。 */
    public static List<Recipe> all() {
        return BeamRecipeData.server().all();
    }

    /** 某台机器的配方（按表内顺序）；服务端机器结算用。 */
    public static List<Recipe> forMachine(FissionMachineKind machine) {
        return BeamRecipeData.server().table(machine).entries();
    }

    /** JEI 展示用：读客户端资源包里的同一份配方。 */
    public static List<Recipe> clientForMachine(FissionMachineKind machine) {
        return BeamRecipeData.client().table(machine).entries();
    }

    private BeamRecipes() {}
}
