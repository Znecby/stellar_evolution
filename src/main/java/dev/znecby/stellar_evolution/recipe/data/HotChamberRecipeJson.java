package dev.znecby.stellar_evolution.recipe.data;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.znecby.stellar_evolution.StellarEvolution;
import dev.znecby.stellar_evolution.thermal.HotChamberRecipe;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * 热室配方的一条 JSON（P4）：<strong>只吃物品</strong>（精确物品 + 可选标签输入），能源走热压差网络。
 *
 * <pre>
 * {
 *   "type": "hot_chamber",
 *   "priority": 0,
 *   "duration": 200,
 *   "pressure": 0,
 *   "inputs": {
 *     "items": [{ "item": "minecraft:iron_ingot", "count": 1 },
 *               { "item": "minecraft:coal", "count": 2 }],
 *     "tags":  [{ "tag": "stellar_evolution:steel_feed", "count": 8,
 *                 "item": "stellar_evolution:iron_dust" }]
 *   },
 *   "outputs": { "items": [{ "item": "stellar_evolution:steel_ingot", "count": 1 }] }
 * }
 * </pre>
 *
 * <p>{@code pressure} = 等压值（0 = 默认配方组）；标签输入里的 {@code item} 只作为 JEI 图标。
 * 工具 / 护甲这类可损坏物品在匹配时只看物品类型（耐久与附魔不参与），与代码表口径一致。
 */
public record HotChamberRecipeJson(Identifier id,
                                   int priority,
                                   boolean disabled,
                                   int duration,
                                   int pressure,
                                   List<ItemSpec> itemIns,
                                   List<TagSpec> tagIns,
                                   List<ItemSpec> itemOuts,
                                   @Nullable String neededMod) {

    /** 精确物品输入 / 产物：id + 数量。 */
    public record ItemSpec(String item, int count) {}

    /** 标签输入：标签 + 数量 + JEI 图标物品。 */
    public record TagSpec(String tag, int count, String item) {}

    /** 解析一个配方文件；失败抛 {@link RecipeJsonException}（加载器收集成「跳过 + 日志」）。 */
    public static HotChamberRecipeJson parse(Identifier id, JsonObject json) {
        try {
            String type = optString(json, "type", "hot_chamber");
            if (!"hot_chamber".equals(type)) {
                throw new RecipeJsonException("type 必须是 hot_chamber，实际为 " + type);
            }
            int priority = json.has("priority") ? json.get("priority").getAsInt() : 1000;
            boolean disabled = json.has("disabled") && json.get("disabled").getAsBoolean();
            int duration = json.has("duration") ? json.get("duration").getAsInt() : 200;
            if (duration <= 0) {
                throw new RecipeJsonException("duration 必须为正数：" + duration);
            }
            int pressure = json.has("pressure") ? json.get("pressure").getAsInt() : 0;
            JsonObject inputs = optObject(json, "inputs");
            JsonObject outputs = optObject(json, "outputs");
            return new HotChamberRecipeJson(id, priority, disabled, duration, pressure,
                    readItems(inputs), readTags(inputs), readItemOutputs(outputs),
                    json.has("needed_mod") ? json.get("needed_mod").getAsString() : null);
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
    public static HotChamberRecipeJson fromRow(Identifier id, int priority, HotChamberRecipe recipe) {
        List<ItemSpec> itemIns = new ArrayList<>(recipe.itemInputs().size());
        for (ItemStack stack : recipe.itemInputs()) {
            itemIns.add(new ItemSpec(itemId(stack.getItem()), stack.getCount()));
        }
        List<TagSpec> tagIns = new ArrayList<>(recipe.tagInputs().size());
        for (HotChamberRecipe.TagInput tag : recipe.tagInputs()) {
            tagIns.add(new TagSpec(tag.tag().location().toString(), tag.count(), itemId(tag.display().getItem())));
        }
        List<ItemSpec> itemOuts = new ArrayList<>(recipe.itemOutputs().size());
        for (ItemStack stack : recipe.itemOutputs()) {
            itemOuts.add(new ItemSpec(itemId(stack.getItem()), stack.getCount()));
        }
        return new HotChamberRecipeJson(id, priority, false, recipe.duration(), recipe.pressure(),
                itemIns, tagIns, itemOuts, null);
    }

    /** 转成运行时配方（id 只用于排序 / 覆盖，不进记录）。 */
    public HotChamberRecipe toRow() {
        List<ItemStack> items = new ArrayList<>(itemIns.size());
        for (ItemSpec spec : itemIns) {
            items.add(new ItemStack(requireItem(spec.item()), spec.count()));
        }
        List<HotChamberRecipe.TagInput> tags = new ArrayList<>(tagIns.size());
        for (TagSpec spec : tagIns) {
            tags.add(new HotChamberRecipe.TagInput(parseTag(spec.tag()), spec.count(),
                    new ItemStack(requireItem(spec.item()))));
        }
        List<ItemStack> outputs = new ArrayList<>(itemOuts.size());
        for (ItemSpec spec : itemOuts) {
            outputs.add(new ItemStack(requireItem(spec.item()), spec.count()));
        }
        return new HotChamberRecipe(items, tags, outputs, duration, pressure);
    }

    /** 序列化成 JSON。 */
    public JsonObject toJson() {
        JsonObject root = new JsonObject();
        root.addProperty("type", "hot_chamber");
        root.addProperty("priority", priority);
        if (disabled) {
            root.addProperty("disabled", true);
        }
        root.addProperty("duration", duration);
        root.addProperty("pressure", pressure);
        JsonObject inputs = new JsonObject();
        if (!itemIns.isEmpty()) {
            inputs.add("items", writeItems(itemIns));
        }
        if (!tagIns.isEmpty()) {
            JsonArray tags = new JsonArray();
            for (TagSpec tag : tagIns) {
                JsonObject object = new JsonObject();
                object.addProperty("tag", tag.tag());
                object.addProperty("count", tag.count());
                object.addProperty("item", tag.item());
                tags.add(object);
            }
            inputs.add("tags", tags);
        }
        root.add("inputs", inputs);
        JsonObject outputs = new JsonObject();
        outputs.add("items", writeItems(itemOuts));
        root.add("outputs", outputs);
        if (neededMod != null) {
            root.addProperty("needed_mod", neededMod);
        }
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

    private static List<TagSpec> readTags(@Nullable JsonObject section) {
        if (section == null || !section.has("tags")) {
            return List.of();
        }
        List<TagSpec> list = new ArrayList<>();
        for (JsonElement element : section.getAsJsonArray("tags")) {
            JsonObject object = asObject(element);
            list.add(new TagSpec(requireString(object, "tag"), requireCount(object),
                    requireString(object, "item")));
        }
        return List.copyOf(list);
    }

    private static List<ItemSpec> readItemOutputs(@Nullable JsonObject section) {
        if (section == null || !section.has("items")) {
            throw new RecipeJsonException("outputs.items 不能为空");
        }
        List<ItemSpec> list = new ArrayList<>();
        for (JsonElement element : section.getAsJsonArray("items")) {
            JsonObject object = asObject(element);
            list.add(new ItemSpec(requireString(object, "item"), requireCount(object)));
        }
        if (list.isEmpty()) {
            throw new RecipeJsonException("outputs.items 不能为空");
        }
        return List.copyOf(list);
    }

    // ------------------------------------------------------------------ 写

    private static JsonArray writeItems(List<ItemSpec> items) {
        JsonArray array = new JsonArray();
        for (ItemSpec item : items) {
            JsonObject object = new JsonObject();
            object.addProperty("item", item.item());
            object.addProperty("count", item.count());
            array.add(object);
        }
        return array;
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

    private static Item requireItem(String raw) {
        Identifier id = Identifier.tryParse(raw);
        if (id == null) {
            throw new RecipeJsonException("非法 id：" + raw);
        }
        return BuiltInRegistries.ITEM.getOptional(id)
                .orElseThrow(() -> new RecipeJsonException("未知物品：" + raw));
    }

    private static TagKey<Item> parseTag(String raw) {
        Identifier id = Identifier.tryParse(raw);
        if (id == null) {
            throw new RecipeJsonException("非法标签 id：" + raw);
        }
        return TagKey.create(Registries.ITEM, id);
    }

    private static String itemId(Item item) {
        return BuiltInRegistries.ITEM.getKey(item).toString();
    }
}
