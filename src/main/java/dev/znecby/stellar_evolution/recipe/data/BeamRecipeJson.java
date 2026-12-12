package dev.znecby.stellar_evolution.recipe.data;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.znecby.stellar_evolution.StellarEvolution;
import dev.znecby.stellar_evolution.fission.FissionMachineKind;
import dev.znecby.stellar_evolution.particle.BeamRecipes;
import dev.znecby.stellar_evolution.stream.StreamType;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import org.jetbrains.annotations.Nullable;

/**
 * 束流配方的一条 JSON（P3）：辐照仓（单路流）/ 对撞机（多路流）/ ADS。
 *
 * <pre>
 * {
 *   "type": "beam",
 *   "machine": "collider",
 *   "priority": 6,
 *   "stream_demands": [
 *     { "stream": "uranium_ion", "demand": 4.0, "required": 6000.0 },
 *     { "stream": "lead_ion", "demand": 2.0, "required": 3000.0 }
 *   ],
 *   "inputs":  { "items": [{ "item": "stellar_evolution:superheavy_precursor", "count": 1 }] },
 *   "outputs": { "items": [{ "item": "stellar_evolution:superheavy_element", "count": 2 }] },
 *   "stream_output": "muon",
 *   "stream_rate": 0.4,
 *   "min_ring_level": 0
 * }
 * </pre>
 *
 * <p>{@code inputs.items} 最多一格（束流机器只有单一靶料槽）；只吃流体的配方省略 {@code items}。
 */
public record BeamRecipeJson(Identifier id,
                             FissionMachineKind machine,
                             int priority,
                             boolean disabled,
                             List<Demand> demands,
                             @Nullable ItemSpec input,
                             List<FluidSpec> fluidIns,
                             List<ItemSpec> itemOuts,
                             List<FluidSpec> fluidOuts,
                             @Nullable StreamType outputStream,
                             double outputRate,
                             int minRingLevel) {

    /** 一路束流需求：类型 + 需求值 + 门槛。 */
    public record Demand(StreamType stream, double demand, double required) {}

    /** 靶料（单物品 + 数量）。 */
    public record ItemSpec(String item, int count) {}

    /** 流体规格：id + 量（mB）。 */
    public record FluidSpec(String fluid, int amount) {}

    /** 解析一个配方文件；失败抛 {@link RecipeJsonException}（加载器收集成「跳过 + 日志」）。 */
    public static BeamRecipeJson parse(Identifier id, JsonObject json) {
        try {
            String type = optString(json, "type", "beam");
            if (!"beam".equals(type)) {
                throw new RecipeJsonException("type 必须是 beam，实际为 " + type);
            }
            String machineId = requireString(json, "machine");
            FissionMachineKind machine = FissionMachineKind.byId(machineId);
            if (machine == null) {
                throw new RecipeJsonException("未知机种 machine=" + machineId);
            }
            int priority = json.has("priority") ? json.get("priority").getAsInt() : 1000;
            boolean disabled = json.has("disabled") && json.get("disabled").getAsBoolean();
            List<Demand> demands = readDemands(json);
            if (demands.isEmpty()) {
                throw new RecipeJsonException("stream_demands 不能为空");
            }
            JsonObject inputs = optObject(json, "inputs");
            JsonObject outputs = optObject(json, "outputs");
            return new BeamRecipeJson(id, machine, priority, disabled, demands,
                    readInput(inputs),
                    readFluids(inputs),
                    readItems(outputs),
                    readFluids(outputs),
                    json.has("stream_output") ? requireStream(json.get("stream_output").getAsString()) : null,
                    json.has("stream_rate") ? json.get("stream_rate").getAsDouble() : 0.0D,
                    json.has("min_ring_level") ? json.get("min_ring_level").getAsInt() : 0);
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
    public static BeamRecipeJson fromRow(int priority, BeamRecipes.Recipe recipe) {
        List<Demand> demands = new ArrayList<>(recipe.demands().size());
        for (BeamRecipes.StreamDemand demand : recipe.demands()) {
            demands.add(new Demand(demand.type(), demand.demand(), demand.required()));
        }
        List<ItemSpec> itemOuts = new ArrayList<>(recipe.outputs().size());
        for (BeamRecipes.Output output : recipe.outputs()) {
            itemOuts.add(new ItemSpec(itemId(output.item()), output.count()));
        }
        List<FluidSpec> fluidIns = new ArrayList<>(recipe.fluidInputs().size());
        for (BeamRecipes.FluidInput input : recipe.fluidInputs()) {
            fluidIns.add(new FluidSpec(fluidId(input.fluid()), input.amount()));
        }
        List<FluidSpec> fluidOuts = new ArrayList<>(recipe.fluidOutputs().size());
        for (BeamRecipes.FluidOutput output : recipe.fluidOutputs()) {
            fluidOuts.add(new FluidSpec(fluidId(output.fluid()), output.amount()));
        }
        ItemSpec input = recipe.input() == null
                ? null : new ItemSpec(itemId(recipe.input()), recipe.inputCount());
        return new BeamRecipeJson(
                Identifier.fromNamespaceAndPath(StellarEvolution.MOD_ID, recipe.id()),
                recipe.machine(), priority, false, demands, input,
                fluidIns, itemOuts, fluidOuts,
                recipe.outputStream(), recipe.outputRate(), recipe.minRingLevel());
    }

    /** 转成运行时配方（id 用文件名，保持与代码表 id 一致）。 */
    public BeamRecipes.Recipe toRow() {
        List<BeamRecipes.StreamDemand> streamDemands = new ArrayList<>(demands.size());
        for (Demand demand : demands) {
            streamDemands.add(new BeamRecipes.StreamDemand(demand.stream(), demand.demand(), demand.required()));
        }
        List<BeamRecipes.Output> outputs = new ArrayList<>(itemOuts.size());
        for (ItemSpec spec : itemOuts) {
            outputs.add(new BeamRecipes.Output(requireItem(spec.item()), spec.count()));
        }
        List<BeamRecipes.FluidInput> fluidInputs = new ArrayList<>(fluidIns.size());
        for (FluidSpec spec : fluidIns) {
            fluidInputs.add(new BeamRecipes.FluidInput(requireFluid(spec.fluid()), spec.amount()));
        }
        List<BeamRecipes.FluidOutput> fluidOutputs = new ArrayList<>(fluidOuts.size());
        for (FluidSpec spec : fluidOuts) {
            fluidOutputs.add(new BeamRecipes.FluidOutput(requireFluid(spec.fluid()), spec.amount()));
        }
        return new BeamRecipes.Recipe(id.getPath(), machine, streamDemands,
                input == null ? null : requireItem(input.item()),
                input == null ? 0 : input.count(),
                outputs, fluidInputs, fluidOutputs, outputStream, outputRate, minRingLevel);
    }

    /** 序列化成 JSON。 */
    public JsonObject toJson() {
        JsonObject root = new JsonObject();
        root.addProperty("type", "beam");
        root.addProperty("machine", machine.id());
        root.addProperty("priority", priority);
        if (disabled) {
            root.addProperty("disabled", true);
        }
        JsonArray streamDemands = new JsonArray();
        for (Demand demand : demands) {
            JsonObject object = new JsonObject();
            object.addProperty("stream", demand.stream().id());
            object.addProperty("demand", demand.demand());
            object.addProperty("required", demand.required());
            streamDemands.add(object);
        }
        root.add("stream_demands", streamDemands);
        root.add("inputs", writeSection(input, fluidIns));
        root.add("outputs", writeSection(itemOuts, fluidOuts));
        if (outputStream != null) {
            root.addProperty("stream_output", outputStream.id());
            root.addProperty("stream_rate", outputRate);
        }
        if (minRingLevel > 0) {
            root.addProperty("min_ring_level", minRingLevel);
        }
        return root;
    }

    // ------------------------------------------------------------------ 读（只碰字符串）

    private static List<Demand> readDemands(JsonObject json) {
        if (!json.has("stream_demands")) {
            return List.of();
        }
        List<Demand> list = new ArrayList<>();
        for (JsonElement element : json.getAsJsonArray("stream_demands")) {
            JsonObject object = asObject(element);
            list.add(new Demand(requireStream(requireString(object, "stream")),
                    object.has("demand") ? object.get("demand").getAsDouble() : 1.0D,
                    object.has("required") ? object.get("required").getAsDouble() : 0.0D));
        }
        return List.copyOf(list);
    }

    @Nullable
    private static ItemSpec readInput(@Nullable JsonObject section) {
        if (section == null || !section.has("items")) {
            return null;
        }
        JsonArray items = section.getAsJsonArray("items");
        if (items.isEmpty()) {
            return null;
        }
        if (items.size() > 1) {
            throw new RecipeJsonException("束流配方只能有一格靶料，实际 " + items.size() + " 格");
        }
        JsonObject object = asObject(items.get(0));
        return new ItemSpec(requireString(object, "item"), requireCount(object));
    }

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

    private static JsonObject writeSection(@Nullable ItemSpec input, List<FluidSpec> fluids) {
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
        if (input != null) {
            JsonArray array = new JsonArray();
            JsonObject object = new JsonObject();
            object.addProperty("item", input.item());
            object.addProperty("count", input.count());
            array.add(object);
            section.add("items", array);
        }
        return section;
    }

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

    /** 严格按 id 查粒子流；{@link StreamType#byId} 会静默兜底成 MUON，写错配方时不该放过。 */
    private static StreamType requireStream(String raw) {
        for (StreamType stream : StreamType.values()) {
            if (stream.id().equals(raw)) {
                return stream;
            }
        }
        throw new RecipeJsonException("未知粒子流：" + raw);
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

    private static String fluidId(Fluid fluid) {
        return BuiltInRegistries.FLUID.getKey(fluid).toString();
    }
}
