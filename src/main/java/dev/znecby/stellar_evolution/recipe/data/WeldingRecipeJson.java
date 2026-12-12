package dev.znecby.stellar_evolution.recipe.data;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.znecby.stellar_evolution.StellarEvolution;
import dev.znecby.stellar_evolution.welding.WeldingRecipes;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

/**
 * 焊接配方的一条 JSON（P4）。
 *
 * <pre>
 * {
 *   "type": "welding",
 *   "priority": 0,
 *   "items": [
 *     { "item": "stellar_evolution:tungsten_plate", "count": 1 },
 *     { "item": "stellar_evolution:copper_plate", "count": 1 },
 *     { "item": "stellar_evolution:tungsten_plate", "count": 1 }
 *   ],
 *   "fluid": { "fluid": "stellar_evolution:flux", "amount": 25 },
 *   "output": { "item": "stellar_evolution:rugged_tungsten_welding_plate", "count": 1 },
 *   "duration": 200,
 *   "min_flow_rate": 64.0,
 *   "base_flow_rate": 64.0
 * }
 * </pre>
 *
 * <p>物品输入<strong>固定顺序</strong>（最多 3 格），流体可省略；{@code duration} 是 1.0 倍速的周期刻数。
 */
public record WeldingRecipeJson(Identifier id,
                                int priority,
                                boolean disabled,
                                List<ItemSpec> items,
                                @Nullable FluidSpec fluid,
                                ItemSpec output,
                                int duration,
                                double minFlowRate,
                                double baseFlowRate) {

    /** 物品规格：id + 数量。 */
    public record ItemSpec(String item, int count) {}

    /** 流体规格：id + 量（mB）。 */
    public record FluidSpec(String fluid, int amount) {}

    /** 解析一个配方文件；失败抛 {@link RecipeJsonException}（加载器收集成「跳过 + 日志」）。 */
    public static WeldingRecipeJson parse(Identifier id, JsonObject json) {
        try {
            String type = optString(json, "type", "welding");
            if (!"welding".equals(type)) {
                throw new RecipeJsonException("type 必须是 welding，实际为 " + type);
            }
            int priority = json.has("priority") ? json.get("priority").getAsInt() : 1000;
            boolean disabled = json.has("disabled") && json.get("disabled").getAsBoolean();
            List<ItemSpec> items = readItems(json);
            if (items.isEmpty() || items.size() > 3) {
                throw new RecipeJsonException("items 必须是 1–3 格，实际 " + items.size());
            }
            JsonObject output = optObject(json, "output");
            if (output == null) {
                throw new RecipeJsonException("缺少字段 output");
            }
            int duration = json.has("duration") ? json.get("duration").getAsInt() : 200;
            if (duration <= 0) {
                throw new RecipeJsonException("duration 必须为正数：" + duration);
            }
            double minFlowRate = json.has("min_flow_rate") ? json.get("min_flow_rate").getAsDouble() : 0.0D;
            double baseFlowRate = json.has("base_flow_rate") ? json.get("base_flow_rate").getAsDouble() : 0.0D;
            JsonObject fluid = optObject(json, "fluid");
            return new WeldingRecipeJson(id, priority, disabled, items,
                    fluid == null ? null : new FluidSpec(requireString(fluid, "fluid"), requireAmount(fluid)),
                    new ItemSpec(requireString(output, "item"), requireCount(output)),
                    duration, minFlowRate, baseFlowRate);
        } catch (RecipeJsonException e) {
            throw e;
        } catch (RuntimeException e) {
            throw new RecipeJsonException("解析失败：" + e.getMessage(), e);
        }
    }

    /**
     * 导出用：由现有代码表的一条配方生成 JSON。
     * <p><strong>必须在注册表可用之后调用</strong>（导出工具挂在 {@code ServerStartedEvent}）。
     */
    public static WeldingRecipeJson fromRow(int priority, WeldingRecipes.Recipe recipe) {
        List<ItemSpec> items = new ArrayList<>(recipe.items().size());
        for (ItemStack stack : recipe.items()) {
            items.add(new ItemSpec(itemId(stack.getItem()), stack.getCount()));
        }
        FluidStack fluid = recipe.fluid();
        FluidSpec fluidSpec = fluid.isEmpty()
                ? null
                : new FluidSpec(BuiltInRegistries.FLUID.getKey(fluid.getFluid()).toString(), fluid.getAmount());
        String outputPath = BuiltInRegistries.ITEM.getKey(recipe.output().getItem()).getPath();
        return new WeldingRecipeJson(
                Identifier.fromNamespaceAndPath(StellarEvolution.MOD_ID, "weld_" + outputPath),
                priority, false, items, fluidSpec,
                new ItemSpec(itemId(recipe.output().getItem()), recipe.output().getCount()),
                recipe.duration(), recipe.minFlowRate(), recipe.baseFlowRate());
    }

    /** 转成运行时配方（id 用文件名）。 */
    public WeldingRecipes.Recipe toRow() {
        List<ItemStack> stacks = new ArrayList<>(items.size());
        for (ItemSpec spec : items) {
            stacks.add(new ItemStack(requireItem(spec.item()), spec.count()));
        }
        FluidStack fluidStack = fluid == null
                ? FluidStack.EMPTY : new FluidStack(requireFluid(fluid.fluid()), fluid.amount());
        return new WeldingRecipes.Recipe(List.copyOf(stacks), fluidStack,
                new ItemStack(requireItem(output.item()), output.count()),
                duration, minFlowRate, baseFlowRate);
    }

    /** 序列化成 JSON。 */
    public JsonObject toJson() {
        JsonObject root = new JsonObject();
        root.addProperty("type", "welding");
        root.addProperty("priority", priority);
        if (disabled) {
            root.addProperty("disabled", true);
        }
        JsonArray array = new JsonArray();
        for (ItemSpec item : items) {
            JsonObject object = new JsonObject();
            object.addProperty("item", item.item());
            object.addProperty("count", item.count());
            array.add(object);
        }
        root.add("items", array);
        if (fluid != null) {
            JsonObject object = new JsonObject();
            object.addProperty("fluid", fluid.fluid());
            object.addProperty("amount", fluid.amount());
            root.add("fluid", object);
        }
        JsonObject outputObject = new JsonObject();
        outputObject.addProperty("item", output.item());
        outputObject.addProperty("count", output.count());
        root.add("output", outputObject);
        root.addProperty("duration", duration);
        root.addProperty("min_flow_rate", minFlowRate);
        root.addProperty("base_flow_rate", baseFlowRate);
        return root;
    }

    // ------------------------------------------------------------------ 基础解析

    private static List<ItemSpec> readItems(JsonObject json) {
        if (!json.has("items")) {
            return List.of();
        }
        List<ItemSpec> list = new ArrayList<>();
        for (JsonElement element : json.getAsJsonArray("items")) {
            JsonObject object = asObject(element);
            list.add(new ItemSpec(requireString(object, "item"), requireCount(object)));
        }
        return List.copyOf(list);
    }

    private static JsonObject asObject(JsonElement element) {
        if (!element.isJsonObject()) {
            throw new RecipeJsonException("数组元素必须是 JSON 对象");
        }
        return element.getAsJsonObject();
    }

    private static String requireString(JsonObject object, String key) {
        if (!object.has(key) || !object.get(key).isJsonPrimitive()) {
            throw new RecipeJsonException("缺少字段 " + key);
        }
        return object.get(key).getAsString();
    }

    private static String optString(JsonObject object, String key, String fallback) {
        return object.has(key) ? object.get(key).getAsString() : fallback;
    }

    @Nullable
    private static JsonObject optObject(JsonObject object, String key) {
        if (!object.has(key)) {
            return null;
        }
        return asObject(object.get(key));
    }

    private static int requireCount(JsonObject object) {
        int count = object.has("count") ? object.get("count").getAsInt() : 1;
        if (count <= 0) {
            throw new RecipeJsonException("count 必须为正数：" + count);
        }
        return count;
    }

    private static int requireAmount(JsonObject object) {
        int amount = object.has("amount") ? object.get("amount").getAsInt() : 1;
        if (amount <= 0) {
            throw new RecipeJsonException("amount 必须为正数：" + amount);
        }
        return amount;
    }

    private static Item requireItem(String raw) {
        Identifier id = Identifier.tryParse(raw);
        if (id == null) {
            throw new RecipeJsonException("非法 id：" + raw);
        }
        return BuiltInRegistries.ITEM.getOptional(id)
                .orElseThrow(() -> new RecipeJsonException("未知物品：" + raw));
    }

    private static Fluid requireFluid(String raw) {
        Identifier id = Identifier.tryParse(raw);
        if (id == null) {
            throw new RecipeJsonException("非法 id：" + raw);
        }
        return BuiltInRegistries.FLUID.getOptional(id)
                .orElseThrow(() -> new RecipeJsonException("未知流体：" + raw));
    }

    private static String itemId(Item item) {
        return BuiltInRegistries.ITEM.getKey(item).toString();
    }
}
