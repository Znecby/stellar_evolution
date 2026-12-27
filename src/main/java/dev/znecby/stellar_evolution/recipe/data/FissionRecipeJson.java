package dev.znecby.stellar_evolution.recipe.data;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.znecby.stellar_evolution.StellarEvolution;
import dev.znecby.stellar_evolution.bio.FermentationKinetics;
import dev.znecby.stellar_evolution.fission.FissionMachineKind;
import dev.znecby.stellar_evolution.fission.FissionRecipe;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import org.jetbrains.annotations.Nullable;

/**
 * 裂变配方的一条 JSON（P3）。
 *
 * <p>与石化 / 生化同一套两段式：重载期只解析字符串，{@link #toRow()} 留到首次使用时惰性构造
 * （重载阶段物品 / 流体的 Holder 组件还没绑定）。
 *
 * <pre>
 * {
 *   "type": "fission",
 *   "machine": "ore_leacher",
 *   "priority": 0,
 *   "ticks": 600,
 *   "inputs":  { "items":  [{ "item": "stellar_evolution:uranium_ingot", "count": 2 }],
 *                "fluids": [{ "fluid": "stellar_evolution:nitric_acid", "amount": 250 }] },
 *   "outputs": { "items":  [{ "item": "stellar_evolution:yellowcake", "count": 1 }] },
 *   "conditions": { "band": "mesophilic", "min_flow_rate": 8192.0 }
 * }
 * </pre>
 *
 * <p>物品支持 {@code components}（组件 id → 组件 codec 的 JSON 值），用于浸出渣来源 / 压力罐粒子类型。
 */
public record FissionRecipeJson(Identifier id,
                                FissionMachineKind kind,
                                int priority,
                                boolean disabled,
                                int ticks,
                                List<ItemSpec> itemIns,
                                List<FluidSpec> fluidIns,
                                List<ItemSpec> itemOuts,
                                List<FluidSpec> fluidOuts,
                                @Nullable FermentationKinetics.Band band,
                                double minFlowRate) {

    /** 物品规格：id + 数量 + 数据组件补丁（id → JSON 文本）+ 产物概率（缺省 1，仅产物可用）。 */
    public record ItemSpec(String item, int count, Map<String, String> components, double chance) {}

    /** 流体规格：id + 量（mB）。 */
    public record FluidSpec(String fluid, int amount) {}

    /** 解析一个配方文件；失败抛 {@link RecipeJsonException}（加载器收集成「跳过 + 日志」）。 */
    public static FissionRecipeJson parse(Identifier id, JsonObject json) {
        try {
            String type = optString(json, "type", "fission");
            if (!"fission".equals(type)) {
                throw new RecipeJsonException("type 必须是 fission，实际为 " + type);
            }
            String machineId = requireString(json, "machine");
            FissionMachineKind kind = FissionMachineKind.byId(machineId);
            if (kind == null) {
                throw new RecipeJsonException("未知机种 machine=" + machineId);
            }
            int priority = json.has("priority") ? json.get("priority").getAsInt() : 1000;
            boolean disabled = json.has("disabled") && json.get("disabled").getAsBoolean();
            int ticks = json.has("ticks") ? json.get("ticks").getAsInt() : kind.cycleTicks();
            if (ticks <= 0) {
                throw new RecipeJsonException("ticks 必须为正数：" + ticks);
            }
            JsonObject inputs = optObject(json, "inputs");
            JsonObject outputs = optObject(json, "outputs");
            JsonObject conditions = optObject(json, "conditions");
            return new FissionRecipeJson(id, kind, priority, disabled, ticks,
                    readItems(inputs, false),
                    readFluids(inputs),
                    readItems(outputs, true),
                    readFluids(outputs),
                    readBand(conditions),
                    conditions != null && conditions.has("min_flow_rate")
                            ? conditions.get("min_flow_rate").getAsDouble() : 0.0D);
        } catch (RecipeJsonException e) {
            throw e;
        } catch (RuntimeException e) {
            throw new RecipeJsonException("解析失败：" + e.getMessage(), e);
        }
    }

    /**
     * 导出用：由现有代码表的一条配方生成 JSON。
     * <p><strong>必须在注册表 / 组件可用之后调用</strong>（导出工具挂在 {@code ServerStartedEvent}）。
     */
    public static FissionRecipeJson fromRow(int priority, FissionRecipe recipe) {
        List<ItemSpec> itemIns = new ArrayList<>();
        for (FissionRecipe.ItemIngredient item : recipe.itemInputs()) {
            itemIns.add(itemSpec(item.resource(), item.count(), 1.0D));
        }
        List<FluidSpec> fluidIns = new ArrayList<>();
        for (FissionRecipe.FluidIngredient fluid : recipe.fluidInputs()) {
            fluidIns.add(fluidSpec(fluid.resource(), fluid.amount()));
        }
        List<ItemSpec> itemOuts = new ArrayList<>();
        for (FissionRecipe.ItemIngredient item : recipe.itemOutputs()) {
            itemOuts.add(itemSpec(item.resource(), item.count(), item.chance()));
        }
        List<FluidSpec> fluidOuts = new ArrayList<>();
        for (FissionRecipe.FluidIngredient fluid : recipe.fluidOutputs()) {
            fluidOuts.add(fluidSpec(fluid.resource(), fluid.amount()));
        }
        return new FissionRecipeJson(
                Identifier.fromNamespaceAndPath(StellarEvolution.MOD_ID, recipe.id()),
                recipe.kind(), priority, false, recipe.ticks(),
                itemIns, fluidIns, itemOuts, fluidOuts,
                recipe.requiredBand(), recipe.minFlowRate());
    }

    /**
     * 转成运行时配方（id 用文件名，保持与代码表 id 一致）。
     * <p>会解析物品 / 流体注册表与数据组件，只能在注册表组件绑定之后调用。
     */
    public FissionRecipe toRow() {
        List<FissionRecipe.ItemIngredient> itemIn = new ArrayList<>(itemIns.size());
        for (ItemSpec spec : itemIns) {
            itemIn.add(new FissionRecipe.ItemIngredient(resolveItem(spec), spec.count()));
        }
        List<FissionRecipe.FluidIngredient> fluidIn = new ArrayList<>(fluidIns.size());
        for (FluidSpec spec : fluidIns) {
            fluidIn.add(new FissionRecipe.FluidIngredient(FluidResource.of(requireFluid(spec.fluid())), spec.amount()));
        }
        List<FissionRecipe.ItemIngredient> itemOut = new ArrayList<>(itemOuts.size());
        for (ItemSpec spec : itemOuts) {
            itemOut.add(new FissionRecipe.ItemIngredient(resolveItem(spec), spec.count(), spec.chance()));
        }
        List<FissionRecipe.FluidIngredient> fluidOut = new ArrayList<>(fluidOuts.size());
        for (FluidSpec spec : fluidOuts) {
            fluidOut.add(new FissionRecipe.FluidIngredient(FluidResource.of(requireFluid(spec.fluid())), spec.amount()));
        }
        return new FissionRecipe(id.getPath(), kind, ticks, itemIn, fluidIn, itemOut, fluidOut, band, minFlowRate);
    }

    /** 序列化成 JSON（导出 / 测试用；只写 id 与数值）。 */
    public JsonObject toJson() {
        JsonObject root = new JsonObject();
        root.addProperty("type", "fission");
        root.addProperty("machine", kind.id());
        root.addProperty("priority", priority);
        if (disabled) {
            root.addProperty("disabled", true);
        }
        root.addProperty("ticks", ticks);
        root.add("inputs", writeSection(itemIns, fluidIns));
        root.add("outputs", writeSection(itemOuts, fluidOuts));
        if (band != null || minFlowRate > 0.0D) {
            JsonObject conditions = new JsonObject();
            if (band != null) {
                conditions.addProperty("band", band.name().toLowerCase(java.util.Locale.ROOT));
            }
            if (minFlowRate > 0.0D) {
                conditions.addProperty("min_flow_rate", minFlowRate);
            }
            root.add("conditions", conditions);
        }
        return root;
    }

    // ------------------------------------------------------------------ 读（只碰字符串）

    private static List<ItemSpec> readItems(@Nullable JsonObject section, boolean outputs) {
        if (section == null || !section.has("items")) {
            return List.of();
        }
        List<ItemSpec> list = new ArrayList<>();
        for (JsonElement element : section.getAsJsonArray("items")) {
            JsonObject object = asObject(element);
            double chance = 1.0D;
            if (object.has("chance")) {
                if (!outputs) {
                    throw new RecipeJsonException("chance 只对产物有意义");
                }
                chance = object.get("chance").getAsDouble();
                if (chance <= 0.0D || chance > 1.0D) {
                    throw new RecipeJsonException("chance 必须在 (0, 1] 内：" + chance);
                }
            }
            list.add(new ItemSpec(requireString(object, "item"), requireCount(object), readComponents(object), chance));
        }
        return List.copyOf(list);
    }

    private static Map<String, String> readComponents(JsonObject object) {
        if (!object.has("components")) {
            return Map.of();
        }
        JsonObject components = asObject(object.get("components"));
        Map<String, String> map = new LinkedHashMap<>();
        for (Map.Entry<String, JsonElement> entry : components.entrySet()) {
            map.put(entry.getKey(), entry.getValue().toString());
        }
        return Map.copyOf(map);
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

    @Nullable
    private static FermentationKinetics.Band readBand(@Nullable JsonObject conditions) {
        if (conditions == null || !conditions.has("band")) {
            return null;
        }
        String raw = conditions.get("band").getAsString().toUpperCase(java.util.Locale.ROOT);
        for (FermentationKinetics.Band band : FermentationKinetics.Band.values()) {
            if (band.name().equals(raw)) {
                return band;
            }
        }
        throw new RecipeJsonException("未知温度带 conditions.band=" + raw);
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
                if (item.chance() < 1.0D) {
                    object.addProperty("chance", item.chance());
                }
                if (!item.components().isEmpty()) {
                    JsonObject components = new JsonObject();
                    for (Map.Entry<String, String> entry : item.components().entrySet()) {
                        components.add(entry.getKey(), JsonParser.parseString(entry.getValue()));
                    }
                    object.add("components", components);
                }
                array.add(object);
            }
            section.add("items", array);
        }
        return section;
    }

    // ------------------------------------------------------------------ 运行时解析

    private static ItemResource resolveItem(ItemSpec spec) {
        return RecipeComponents.resolve(requireItem(spec.item()), spec.components());
    }

    private static ItemSpec itemSpec(ItemResource resource, int count, double chance) {
        return new ItemSpec(BuiltInRegistries.ITEM.getKey(resource.getItem()).toString(), count,
                RecipeComponents.encode(resource), chance);
    }

    private static FluidSpec fluidSpec(FluidResource resource, int amount) {
        return new FluidSpec(BuiltInRegistries.FLUID.getKey(resource.getFluid()).toString(), amount);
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
