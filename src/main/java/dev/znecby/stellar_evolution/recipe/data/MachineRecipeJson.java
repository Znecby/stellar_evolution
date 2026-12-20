package dev.znecby.stellar_evolution.recipe.data;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.znecby.stellar_evolution.machine.MachineKind;
import dev.znecby.stellar_evolution.machine.MachineRecipe;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import org.jetbrains.annotations.Nullable;

/**
 * 材料加工机械配方的一条 JSON（P4）：<strong>输入 → 产物</strong>（数量都写在格子里）。
 *
 * <pre>
 * { "type": "machine", "machine": "crusher",
 *   "input": { "item": "minecraft:iron_ore", "count": 1 },
 *   "output": { "item": "minecraft:raw_iron", "count": 3 } }
 *
 * { "type": "machine", "machine": "die_press",
 *   "input": { "item": "minecraft:copper_ingot", "count": 1 },
 *   "mold": "stellar_evolution:plate_mold",
 *   "output": { "item": "stellar_evolution:copper_plate", "count": 1 } }
 *
 * { "type": "machine", "machine": "crusher",
 *   "input": { "tag": "minecraft:logs", "item": "minecraft:oak_log", "count": 1 },
 *   "output": { "item": "stellar_evolution:lignocellulose", "count": 4 } }
 * </pre>
 *
 * <p>标签输入（{@code tag}）表示「任意属于该标签的物品」；{@code item} 只作为 JEI 图标。
 * {@code note_key} 是可选的展示附注（翻译键）。
 * <p>造石机额外支持 {@code fluids}：1–2 种<strong>不同的</strong>流体 id（省略时默认水 + 岩浆），
 * 表示机器相邻 6 格中每种流体至少各有 1 格对应流体源方块；催化剂 {@code input} 不消耗。
 * <p>钢炉没有内置表（执行原版熔炼配方），因此不会出现 {@code machine = steel_furnace} 的 JSON。
 */
public record MachineRecipeJson(Identifier id,
                                MachineKind kind,
                                int priority,
                                boolean disabled,
                                InputSpec input,
                                @Nullable String mold,
                                OutputSpec output,
                                @Nullable String noteKey,
                                @Nullable String neededMod,
                                List<String> fluids) {
    /** 默认流体源：水 + 岩浆（造石机未写 fluids 时使用）。 */
    private static final List<String> DEFAULT_FLUIDS = List.of("minecraft:water", "minecraft:lava");

    public MachineRecipeJson {
        fluids = List.copyOf(fluids);
    }

    /** 输入：物品 id（标签行的展示图标）+ 可选标签 + 数量。 */
    public record InputSpec(String item, @Nullable String tag, int count) {}

    /** 产物：物品 id + 数量。 */
    public record OutputSpec(String item, int count) {}

    /** 解析一个配方文件；失败抛 {@link RecipeJsonException}（加载器收集成「跳过 + 日志」）。 */
    public static MachineRecipeJson parse(Identifier id, JsonObject json) {
        try {
            String type = optString(json, "type", "machine");
            if (!"machine".equals(type)) {
                throw new RecipeJsonException("type 必须是 machine，实际为 " + type);
            }
            String machineId = requireString(json, "machine");
            MachineKind kind = MachineKind.byId(machineId);
            if (kind == null) {
                throw new RecipeJsonException("未知机种 machine=" + machineId);
            }
            if (kind == MachineKind.STEEL_FURNACE) {
                throw new RecipeJsonException("钢炉执行原版熔炼配方，没有内置配方");
            }
            int priority = json.has("priority") ? json.get("priority").getAsInt() : 1000;
            boolean disabled = json.has("disabled") && json.get("disabled").getAsBoolean();
            JsonObject input = optObject(json, "input");
            if (input == null) {
                throw new RecipeJsonException("缺少字段 input");
            }
            JsonObject output = optObject(json, "output");
            if (output == null) {
                throw new RecipeJsonException("缺少字段 output");
            }
            String mold = json.has("mold") ? json.get("mold").getAsString() : null;
            if (kind == MachineKind.DIE_PRESS && mold == null) {
                throw new RecipeJsonException("压模机配方必须写 mold");
            }
            List<String> fluids = parseFluids(json);
            if (kind == MachineKind.STONE_GENERATOR) {
                if (fluids.isEmpty()) {
                    fluids = DEFAULT_FLUIDS;
                }
            } else if (!fluids.isEmpty()) {
                throw new RecipeJsonException("只有造石机支持 fluids 字段");
            }
            return new MachineRecipeJson(id, kind, priority, disabled,
                    new InputSpec(requireString(input, "item"),
                            input.has("tag") ? input.get("tag").getAsString() : null,
                            requireCount(input)),
                    mold,
                    new OutputSpec(requireString(output, "item"), requireCount(output)),
                    json.has("note_key") ? json.get("note_key").getAsString() : null,
                    json.has("needed_mod") ? json.get("needed_mod").getAsString() : null,
                    fluids);
        } catch (RecipeJsonException e) {
            throw e;
        } catch (RuntimeException e) {
            throw new RecipeJsonException("解析失败：" + e.getMessage(), e);
        }
    }

    /**
     * 导出用：由现有代码表的一行生成 JSON。
     * <p><strong>必须在注册表可用之后调用</strong>（导出工具挂在 {@code ServerStartedEvent}）。
     */
    public static MachineRecipeJson fromRow(Identifier id, int priority, MachineKind kind, MachineRecipe row) {
        String tag = row.inputTag() == null ? null : row.inputTag().location().toString();
        String mold = row.mold().isEmpty()
                ? null : BuiltInRegistries.ITEM.getKey(row.mold().getItem()).toString();
        List<String> fluids = row.requiredFluids().stream()
                .map(fluid -> BuiltInRegistries.FLUID.getKey(fluid).toString())
                .toList();
        return new MachineRecipeJson(id, kind, priority, false,
                new InputSpec(itemId(row.input().getItem()), tag, row.input().getCount()),
                mold,
                new OutputSpec(itemId(row.output().getItem()), row.output().getCount()),
                noteKey(row.note()), null, fluids);
    }

    /** 导出文件名（不含 {@code .json}）：机种 + 输入（标签行用 tag）+ 模具。 */
    public static String exportPath(MachineKind kind, MachineRecipe row) {
        StringBuilder path = new StringBuilder(kind.id()).append('_');
        if (row.inputTag() != null) {
            path.append("tag_").append(row.inputTag().location().getPath());
        } else {
            path.append(BuiltInRegistries.ITEM.getKey(row.input().getItem()).getPath());
        }
        if (!row.mold().isEmpty()) {
            path.append('_').append(BuiltInRegistries.ITEM.getKey(row.mold().getItem()).getPath());
        }
        return path.toString();
    }

    /** 转成运行时行（id 只用于排序 / 覆盖，不进 {@link MachineRecipe}）。 */
    public MachineRecipe toRow() {
        TagKey<Item> tag = input.tag() == null ? null
                : TagKey.create(Registries.ITEM, parseId(input.tag()));
        ItemStack moldStack = mold == null ? ItemStack.EMPTY : new ItemStack(requireItem(mold));
        Component note = noteKey == null ? null : Component.translatable(noteKey);
        List<Fluid> fluidValues = new ArrayList<>(fluids.size());
        for (String fluidId : fluids) {
            fluidValues.add(BuiltInRegistries.FLUID.getOptional(parseId(fluidId))
                    .orElseThrow(() -> new RecipeJsonException("未知流体：" + fluidId)));
        }
        return new MachineRecipe(new ItemStack(requireItem(input.item()), input.count()),
                new ItemStack(requireItem(output.item()), output.count()),
                moldStack, tag, note, fluidValues);
    }

    /** 序列化成 JSON。 */
    public JsonObject toJson() {
        JsonObject root = new JsonObject();
        root.addProperty("type", "machine");
        root.addProperty("machine", kind.id());
        root.addProperty("priority", priority);
        if (disabled) {
            root.addProperty("disabled", true);
        }
        JsonObject inputObject = new JsonObject();
        if (input.tag() != null) {
            inputObject.addProperty("tag", input.tag());
        }
        inputObject.addProperty("item", input.item());
        inputObject.addProperty("count", input.count());
        root.add("input", inputObject);
        if (mold != null) {
            root.addProperty("mold", mold);
        }
        JsonObject outputObject = new JsonObject();
        outputObject.addProperty("item", output.item());
        outputObject.addProperty("count", output.count());
        root.add("output", outputObject);
        if (noteKey != null) {
            root.addProperty("note_key", noteKey);
        }
        if (neededMod != null) {
            root.addProperty("needed_mod", neededMod);
        }
        if (!fluids.isEmpty()) {
            JsonArray fluidArray = new JsonArray();
            for (String fluid : fluids) {
                fluidArray.add(fluid);
            }
            root.add("fluids", fluidArray);
        }
        return root;
    }

    // ------------------------------------------------------------------ 基础解析

    @Nullable
    private static String noteKey(@Nullable Component note) {
        if (note != null && note.getContents() instanceof TranslatableContents translatable) {
            return translatable.getKey();
        }
        return null;
    }

    /** 可选 fluids：1–2 种不同流体；缺省返回空表（由调用方按机种决定是否用默认水+岩浆）。 */
    private static List<String> parseFluids(JsonObject json) {
        if (!json.has("fluids")) {
            return List.of();
        }
        JsonElement element = json.get("fluids");
        if (!element.isJsonArray()) {
            throw new RecipeJsonException("字段 fluids 必须是 JSON 数组");
        }
        JsonArray array = element.getAsJsonArray();
        if (array.isEmpty() || array.size() > 2) {
            throw new RecipeJsonException("fluids 需要 1–2 种不同流体，实际 " + array.size() + " 种");
        }
        List<String> parsed = new ArrayList<>(array.size());
        for (JsonElement entry : array) {
            if (!entry.isJsonPrimitive() || !entry.getAsJsonPrimitive().isString()) {
                throw new RecipeJsonException("fluids 的元素必须是流体 id 字符串");
            }
            String raw = entry.getAsString();
            parseId(raw);
            if (parsed.contains(raw)) {
                throw new RecipeJsonException("fluids 不能包含重复流体：" + raw);
            }
            parsed.add(raw);
        }
        return List.copyOf(parsed);
    }

    private static JsonObject optObject(JsonObject object, String key) {
        if (!object.has(key)) {
            return null;
        }
        JsonElement element = object.get(key);
        if (!element.isJsonObject()) {
            throw new RecipeJsonException("字段 " + key + " 必须是 JSON 对象");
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

    private static int requireCount(JsonObject object) {
        int count = object.has("count") ? object.get("count").getAsInt() : 1;
        if (count <= 0) {
            throw new RecipeJsonException("count 必须为正数：" + count);
        }
        return count;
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

    private static String itemId(Item item) {
        return BuiltInRegistries.ITEM.getKey(item).toString();
    }
}
