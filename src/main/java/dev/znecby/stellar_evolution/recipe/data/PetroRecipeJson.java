package dev.znecby.stellar_evolution.recipe.data;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.znecby.stellar_evolution.StellarEvolution;
import dev.znecby.stellar_evolution.petro.PetroLine;
import dev.znecby.stellar_evolution.petro.PetroMachineKind;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import org.jetbrains.annotations.Nullable;

/**
 * 石化配方的一条 JSON（数据化试点，P0/P1）。
 *
 * <p><strong>解析只碰字符串</strong>：数据包重载阶段物品 / 流体的 Holder 组件还没绑定，
 * 此时构造 {@code FluidResource} / {@code ItemResource} 会直接抛
 * {@code NullPointerException: Components not bound yet}。所以本记录在重载期只保存 id 与数值，
 * 真正转成 {@link PetroLine.Row}（{@link #toRow()}）留到首次使用时（机器 tick / JEI 注册）再做。
 *
 * <p>字段口径见 {@code docs/design/配方全量数据化方案.md}：
 * <pre>
 * {
 *   "type": "petro",
 *   "machine": "distillation_tower",
 *   "priority": 100,
 *   "note": "原油 1000 → …",
 *   "inputs":  { "fluids": [{ "fluid": "stellar_evolution:crude_oil", "amount": 1000 }] },
 *   "outputs": { "fluids": [{ "fluid": "stellar_evolution:naphtha", "amount": 250 }],
 *                "items":  [{ "item": "stellar_evolution:sulfur_dust", "count": 1 }] },
 *   "catalyst": "stellar_evolution:iron_plate"
 * }
 * </pre>
 *
 * <p>物品输入支持标签：{@code { "tag": "minecraft:logs_that_burn", "count": 4, "item": "minecraft:oak_log" }}，
 * 其中 {@code item} 只作为 JEI 展示代表。
 */
public record PetroRecipeJson(Identifier id,
                              PetroMachineKind machine,
                              int priority,
                              boolean disabled,
                              String note,
                              List<ItemSpec> itemIns,
                              List<FluidSpec> fluidIns,
                              List<ItemSpec> itemOuts,
                              List<FluidSpec> fluidOuts,
                              @Nullable String catalyst) {

    /** 物品规格：id + 数量（+ 可选的标签匹配）。 */
    public record ItemSpec(String item, @Nullable String tag, int count) {}

    /** 流体规格：id + 量（mB）。 */
    public record FluidSpec(String fluid, int amount) {}

    /** 解析一个配方文件；失败抛 {@link RecipeJsonException}（加载器收集成「跳过 + 日志」）。 */
    public static PetroRecipeJson parse(Identifier id, JsonObject json) {
        try {
            String type = optString(json, "type", "petro");
            if (!"petro".equals(type)) {
                throw new RecipeJsonException("type 必须是 petro，实际为 " + type);
            }
            String machineId = requireString(json, "machine");
            PetroMachineKind machine = PetroMachineKind.byId(machineId);
            if (machine == null) {
                throw new RecipeJsonException("未知机种 machine=" + machineId);
            }
            int priority = json.has("priority") ? json.get("priority").getAsInt() : 1000;
            boolean disabled = json.has("disabled") && json.get("disabled").getAsBoolean();
            String note = optString(json, "note", "");
            JsonObject inputs = optObject(json, "inputs");
            JsonObject outputs = optObject(json, "outputs");
            return new PetroRecipeJson(id, machine, priority, disabled, note,
                    readItems(inputs),
                    readFluids(inputs),
                    readItems(outputs),
                    readFluids(outputs),
                    json.has("catalyst") ? json.get("catalyst").getAsString() : null);
        } catch (RecipeJsonException e) {
            throw e;
        } catch (RuntimeException e) {
            throw new RecipeJsonException("解析失败：" + e.getMessage(), e);
        }
    }

    /**
     * 导出用：由现有代码表的一行生成 JSON。
     * <p><strong>必须在注册表 / 组件可用之后调用</strong>（导出工具挂在 {@code ServerStartedEvent}）。
     */
    public static PetroRecipeJson fromRow(int priority, PetroLine.Row row) {
        List<ItemSpec> itemIns = new ArrayList<>();
        for (PetroLine.ItemIn item : row.itemInputs()) {
            itemIns.add(new ItemSpec(itemId(item.resource()), item.tag() == null ? null
                    : item.tag().location().toString(), item.count()));
        }
        List<FluidSpec> fluidIns = new ArrayList<>();
        for (PetroLine.FluidIn fluid : row.fluidInputs()) {
            fluidIns.add(new FluidSpec(fluidId(fluid.resource()), fluid.amount()));
        }
        List<ItemSpec> itemOuts = new ArrayList<>();
        for (PetroLine.ItemOut item : row.itemOutputs()) {
            itemOuts.add(new ItemSpec(itemId(item.resource()), null, item.count()));
        }
        List<FluidSpec> fluidOuts = new ArrayList<>();
        for (PetroLine.FluidOut fluid : row.fluidOutputs()) {
            fluidOuts.add(new FluidSpec(fluidId(fluid.resource()), fluid.amount()));
        }
        return new PetroRecipeJson(
                Identifier.fromNamespaceAndPath(StellarEvolution.MOD_ID, row.id()),
                row.kind(), priority, false, row.note(),
                itemIns, fluidIns, itemOuts, fluidOuts,
                row.catalyst() == null ? null : BuiltInRegistries.ITEM.getKey(row.catalyst()).toString());
    }

    /**
     * 转成运行时行（id 用文件名，保持与代码表 id 一致）。
     * <p>会解析物品 / 流体注册表，只能在注册表组件绑定之后调用。
     */
    public PetroLine.Row toRow() {
        List<PetroLine.FluidIn> fluidIn = new ArrayList<>(fluidIns.size());
        for (FluidSpec spec : fluidIns) {
            fluidIn.add(new PetroLine.FluidIn(FluidResource.of(requireFluid(spec.fluid())), spec.amount()));
        }
        List<PetroLine.ItemIn> itemIn = new ArrayList<>(itemIns.size());
        for (ItemSpec spec : itemIns) {
            TagKey<Item> tag = spec.tag() == null
                    ? null
                    : TagKey.create(Registries.ITEM, parseId(spec.tag()));
            itemIn.add(new PetroLine.ItemIn(ItemResource.of(requireItem(spec.item())), spec.count(), tag));
        }
        List<PetroLine.FluidOut> fluidOut = new ArrayList<>(fluidOuts.size());
        for (FluidSpec spec : fluidOuts) {
            fluidOut.add(new PetroLine.FluidOut(FluidResource.of(requireFluid(spec.fluid())), spec.amount()));
        }
        List<PetroLine.ItemOut> itemOut = new ArrayList<>(itemOuts.size());
        for (ItemSpec spec : itemOuts) {
            itemOut.add(new PetroLine.ItemOut(ItemResource.of(requireItem(spec.item())), spec.count()));
        }
        return new PetroLine.Row(id.getPath(), machine, note,
                fluidIn, itemIn, fluidOut, itemOut,
                catalyst == null ? null : requireItem(catalyst));
    }

    /** 序列化成 JSON（导出 / 测试用；只写 id 与数值）。 */
    public JsonObject toJson() {
        JsonObject root = new JsonObject();
        root.addProperty("type", "petro");
        root.addProperty("machine", machine.id());
        root.addProperty("priority", priority);
        if (disabled) {
            root.addProperty("disabled", true);
        }
        if (!note.isEmpty()) {
            root.addProperty("note", note);
        }
        root.add("inputs", writeSection(itemIns, fluidIns));
        root.add("outputs", writeSection(itemOuts, fluidOuts));
        if (catalyst != null) {
            root.addProperty("catalyst", catalyst);
        }
        return root;
    }

    // ------------------------------------------------------------------ 读（只碰字符串）

    private static List<ItemSpec> readItems(JsonObject section) {
        if (section == null || !section.has("items")) {
            return List.of();
        }
        List<ItemSpec> list = new ArrayList<>();
        for (JsonElement element : section.getAsJsonArray("items")) {
            JsonObject object = asObject(element);
            list.add(new ItemSpec(requireString(object, "item"),
                    object.has("tag") ? object.get("tag").getAsString() : null,
                    requireCount(object)));
        }
        return List.copyOf(list);
    }

    private static List<FluidSpec> readFluids(JsonObject section) {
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
                if (item.tag() != null) {
                    object.addProperty("tag", item.tag());
                }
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

    private static Identifier parseId(String raw) {
        Identifier id = Identifier.tryParse(raw);
        if (id == null) {
            throw new RecipeJsonException("非法 id：" + raw);
        }
        return id;
    }

    private static Item requireItem(String raw) {
        Identifier id = parseId(raw);
        return BuiltInRegistries.ITEM.getOptional(id)
                .orElseThrow(() -> new RecipeJsonException("未知物品：" + raw));
    }

    private static Fluid requireFluid(String raw) {
        Identifier id = parseId(raw);
        return BuiltInRegistries.FLUID.getOptional(id)
                .orElseThrow(() -> new RecipeJsonException("未知流体：" + raw));
    }

    private static String itemId(ItemResource resource) {
        return BuiltInRegistries.ITEM.getKey(resource.getItem()).toString();
    }

    private static String fluidId(FluidResource resource) {
        return BuiltInRegistries.FLUID.getKey(resource.getFluid()).toString();
    }
}
