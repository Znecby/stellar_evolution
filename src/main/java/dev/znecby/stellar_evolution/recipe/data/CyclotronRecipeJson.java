package dev.znecby.stellar_evolution.recipe.data;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.znecby.stellar_evolution.StellarEvolution;
import dev.znecby.stellar_evolution.hep.CyclotronRecipe;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.material.Fluid;
import org.jetbrains.annotations.Nullable;

/**
 * 回旋加速器配方的一条 JSON（P3）：<strong>粉 ×N + 差速需求 → 物品 / 流体</strong>。
 *
 * <pre>
 * {
 *   "type": "cyclotron",
 *   "priority": 0,
 *   "input": { "item": "stellar_evolution:lithium_dust", "count": 1 },
 *   "demand": 115200.0,
 *   "outputs": { "fluids": [{ "fluid": "stellar_evolution:tritium", "amount": 1000 }] }
 * }
 * </pre>
 *
 * <p>回旋加速器没有「周期」概念（结算是按电荷批量做的），所以没有 {@code ticks}。
 */
public record CyclotronRecipeJson(Identifier id,
                                  int priority,
                                  boolean disabled,
                                  String input,
                                  int inputCount,
                                  double demand,
                                  List<ItemSpec> itemOuts,
                                  List<FluidSpec> fluidOuts) {

    /** 物品产出。 */
    public record ItemSpec(String item, int count) {}

    /** 流体产出（mB）。 */
    public record FluidSpec(String fluid, int amount) {}

    /** 解析一个配方文件；失败抛 {@link RecipeJsonException}（加载器收集成「跳过 + 日志」）。 */
    public static CyclotronRecipeJson parse(Identifier id, JsonObject json) {
        try {
            String type = optString(json, "type", "cyclotron");
            if (!"cyclotron".equals(type)) {
                throw new RecipeJsonException("type 必须是 cyclotron，实际为 " + type);
            }
            int priority = json.has("priority") ? json.get("priority").getAsInt() : 1000;
            boolean disabled = json.has("disabled") && json.get("disabled").getAsBoolean();
            JsonObject input = optObject(json, "input");
            if (input == null) {
                throw new RecipeJsonException("缺少字段 input");
            }
            double demand = json.has("demand") ? json.get("demand").getAsDouble() : 0.0D;
            if (demand <= 0.0D) {
                throw new RecipeJsonException("demand 必须为正数：" + demand);
            }
            JsonObject outputs = optObject(json, "outputs");
            return new CyclotronRecipeJson(id, priority, disabled,
                    requireString(input, "item"), requireCount(input), demand,
                    readItems(outputs), readFluids(outputs));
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
    public static CyclotronRecipeJson fromRow(int priority, CyclotronRecipe recipe) {
        List<ItemSpec> itemOuts = new ArrayList<>(recipe.itemOutputs().size());
        for (CyclotronRecipe.ItemOutput output : recipe.itemOutputs()) {
            itemOuts.add(new ItemSpec(BuiltInRegistries.ITEM.getKey(output.item()).toString(), output.count()));
        }
        List<FluidSpec> fluidOuts = new ArrayList<>(recipe.fluidOutputs().size());
        for (CyclotronRecipe.FluidOutput output : recipe.fluidOutputs()) {
            fluidOuts.add(new FluidSpec(BuiltInRegistries.FLUID.getKey(output.fluid()).toString(), output.amount()));
        }
        return new CyclotronRecipeJson(
                Identifier.fromNamespaceAndPath(StellarEvolution.MOD_ID, recipe.id()),
                priority, false, BuiltInRegistries.ITEM.getKey(recipe.input()).toString(),
                recipe.inputCount(), recipe.demand(), itemOuts, fluidOuts);
    }

    /** 转成运行时配方（id 用文件名，保持与代码表 id 一致）。 */
    public CyclotronRecipe toRow() {
        List<CyclotronRecipe.ItemOutput> items = new ArrayList<>(itemOuts.size());
        for (ItemSpec spec : itemOuts) {
            items.add(new CyclotronRecipe.ItemOutput(requireItem(spec.item()), spec.count()));
        }
        List<CyclotronRecipe.FluidOutput> fluids = new ArrayList<>(fluidOuts.size());
        for (FluidSpec spec : fluidOuts) {
            fluids.add(new CyclotronRecipe.FluidOutput(requireFluid(spec.fluid()), spec.amount()));
        }
        return new CyclotronRecipe(id.getPath(), requireItem(input), inputCount, demand, items, fluids);
    }

    /** 序列化成 JSON。 */
    public JsonObject toJson() {
        JsonObject root = new JsonObject();
        root.addProperty("type", "cyclotron");
        root.addProperty("priority", priority);
        if (disabled) {
            root.addProperty("disabled", true);
        }
        JsonObject inputObject = new JsonObject();
        inputObject.addProperty("item", input);
        inputObject.addProperty("count", inputCount);
        root.add("input", inputObject);
        root.addProperty("demand", demand);
        root.add("outputs", writeSection(itemOuts, fluidOuts));
        return root;
    }

    // ------------------------------------------------------------------ 读（只碰字符串）

    private static List<ItemSpec> readItems(@Nullable JsonObject section) {
        if (section == null || !section.has("items")) {
            return List.of();
        }
        List<ItemSpec> list = new ArrayList<>();
        for (JsonElement element : section.getAsJsonArray("items")) {
            JsonObject object = asObject(element);
            list.add(new ItemSpec(requireString(object, "item"), requireCount(object)));
        }
        return List.copyOf(list);
    }

    private static List<FluidSpec> readFluids(@Nullable JsonObject section) {
        if (section == null || !section.has("fluids")) {
            return List.of();
        }
        List<FluidSpec> list = new ArrayList<>();
        for (JsonElement element : section.getAsJsonArray("fluids")) {
            JsonObject object = asObject(element);
            list.add(new FluidSpec(requireString(object, "fluid"), requireAmount(object)));
        }
        return List.copyOf(list);
    }

    // ------------------------------------------------------------------ 写

    private static JsonObject writeSection(List<ItemSpec> items, List<FluidSpec> fluids) {
        JsonObject section = new JsonObject();
        if (!fluids.isEmpty()) {
            JsonArray array = new JsonArray();
            for (FluidSpec fluid : fluids) {
                JsonObject object = new JsonObject();
                object.addProperty("fluid", fluid.fluid());
                object.addProperty("amount", fluid.amount());
                array.add(object);
            }
            section.add("fluids", array);
        }
        if (!items.isEmpty()) {
            JsonArray array = new JsonArray();
            for (ItemSpec item : items) {
                JsonObject object = new JsonObject();
                object.addProperty("item", item.item());
                object.addProperty("count", item.count());
                array.add(object);
            }
            section.add("items", array);
        }
        return section;
    }

    // ------------------------------------------------------------------ 基础解析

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
}
