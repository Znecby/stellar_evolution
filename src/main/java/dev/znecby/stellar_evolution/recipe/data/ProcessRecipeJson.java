package dev.znecby.stellar_evolution.recipe.data;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.znecby.stellar_evolution.chip.ChipMachineKind;
import dev.znecby.stellar_evolution.chip.ProcessRecipe;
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
 * 工艺机配方 JSON（{@code data/<ns>/recipe_data/process/*.json}）。
 *
 * <pre>
 * 电弧炉：
 * { "type":"process", "machine":"arc_furnace", "priority":1000, "ticks":400,
 *   "temperature":1200.0, "temperature_draw":4.0,
 *   "input":{"item":"minecraft:sand","count":2},
 *   "output":{"item":"minecraft:glass","count":1} }            // 烧结；或 output.fluid + amount → 熔融
 *
 * 切割机：
 * { "type":"process", "machine":"cutter", "priority":1000, "ticks":300,
 *   "input":{"item":"...","count":1}, "output":{"item":"...","count":1},
 *   "fluid_per_tick":{"fluid":"minecraft:water","amount":5} }
 *
 * 蚀刻仪：
 * { "type":"process", "machine":"etcher", "priority":1000, "ticks":300,
 *   "mask":"stellar_evolution:...", "input":{"item":"...","count":1},
 *   "output":{"item":"...","count":1},
 *   "fluid_per_tick":{"fluid":"...","amount":2} }
 *
 * 装配机：
 * { "type":"process", "machine":"assembler", "priority":1000, "ticks":600, "pressure":0,
 *   "inputs":[{"item":"...","count":1}], "outputs":[{"item":"...","count":1}],
 *   "fluid":{"fluid":"...","amount":500} }
 * </pre>
 *
 * <p>本轮只实现解析 / 往返 / 物化与服务器·客户端快照，不提供任何内置配方条目。
 */
public record ProcessRecipeJson(
        Identifier id,
        ChipMachineKind kind,
        int priority,
        boolean disabled,
        int ticks,
        @Nullable InputSpec input,
        @Nullable OutputSpec output,
        double temperature,
        double temperatureDraw,
        @Nullable FluidSpec fluidOutput,
        @Nullable FluidSpec fluidPerTick,
        @Nullable String mask,
        List<InputSpec> inputs,
        List<OutputSpec> outputs,
        int pressure,
        @Nullable FluidSpec fluid,
        @Nullable String neededMod) {

    public ProcessRecipeJson {
        inputs = List.copyOf(inputs);
        outputs = List.copyOf(outputs);
    }

    public record InputSpec(String item, int count) {}

    public record OutputSpec(String item, int count) {}

    public record FluidSpec(String fluid, int amount) {}

    public static ProcessRecipeJson parse(Identifier id, JsonObject json) {
        try {
            String type = optString(json, "type", "process");
            if (!"process".equals(type)) {
                throw new RecipeJsonException("type 必须是 process，实际为 " + type);
            }
            ChipMachineKind kind = ChipMachineKind.byId(requireString(json, "machine"));
            if (kind == null) {
                throw new RecipeJsonException("未知机种 machine=" + json.get("machine").getAsString());
            }
            int priority = json.has("priority") ? json.get("priority").getAsInt() : 1000;
            boolean disabled = json.has("disabled") && json.get("disabled").getAsBoolean();
            int ticks = json.has("ticks") ? json.get("ticks").getAsInt() : 200;
            if (ticks <= 0) {
                throw new RecipeJsonException("ticks 必须为正数：" + ticks);
            }
            String neededMod = json.has("needed_mod") ? json.get("needed_mod").getAsString() : null;

            return switch (kind) {
                case ARC_FURNACE -> parseArcFurnace(id, priority, disabled, ticks, neededMod, json);
                case CUTTER -> parseCutter(id, priority, disabled, ticks, neededMod, json);
                case ETCHER -> parseEtcher(id, priority, disabled, ticks, neededMod, json);
                case ASSEMBLER -> parseAssembler(id, priority, disabled, ticks, neededMod, json);
            };
        } catch (RecipeJsonException e) {
            throw e;
        } catch (RuntimeException e) {
            throw new RecipeJsonException("解析失败：" + e.getMessage(), e);
        }
    }

    private static ProcessRecipeJson parseArcFurnace(Identifier id, int priority, boolean disabled, int ticks,
                                                      @Nullable String neededMod, JsonObject json) {
        InputSpec input = parseInput(requireObject(json, "input"));
        JsonObject output = requireObject(json, "output");
        OutputSpec itemOutput = null;
        FluidSpec fluidOutput = null;
        if (output.has("item")) {
            itemOutput = new OutputSpec(requireIdLike(output, "item"), requireCount(output));
        } else if (output.has("fluid")) {
            fluidOutput = parseFluidSpec(output, "amount");
        } else {
            throw new RecipeJsonException("电弧炉 output 必须包含 item 或 fluid");
        }
        if (!json.has("temperature")) {
            throw new RecipeJsonException("电弧炉配方缺少 temperature");
        }
        double temperature = json.get("temperature").getAsDouble();
        if (temperature < 0.0D) {
            throw new RecipeJsonException("temperature 不能为负：" + temperature);
        }
        double draw = json.has("temperature_draw") ? json.get("temperature_draw").getAsDouble() : 0.0D;
        if (draw < 0.0D) {
            throw new RecipeJsonException("temperature_draw 不能为负：" + draw);
        }
        return new ProcessRecipeJson(id, ChipMachineKind.ARC_FURNACE, priority, disabled, ticks,
                input, itemOutput, temperature, draw, fluidOutput, null, null,
                List.of(), List.of(), 0, null, neededMod);
    }

    private static ProcessRecipeJson parseCutter(Identifier id, int priority, boolean disabled, int ticks,
                                                  @Nullable String neededMod, JsonObject json) {
        InputSpec input = parseInput(requireObject(json, "input"));
        OutputSpec output = parseItemOutput(requireObject(json, "output"));
        FluidSpec fluidPerTick = parseOptionalFluid(json, "fluid_per_tick");
        return new ProcessRecipeJson(id, ChipMachineKind.CUTTER, priority, disabled, ticks,
                input, output, 0.0D, 0.0D, null, fluidPerTick, null,
                List.of(), List.of(), 0, null, neededMod);
    }

    private static ProcessRecipeJson parseEtcher(Identifier id, int priority, boolean disabled, int ticks,
                                                  @Nullable String neededMod, JsonObject json) {
        InputSpec input = parseInput(requireObject(json, "input"));
        OutputSpec output = parseItemOutput(requireObject(json, "output"));
        FluidSpec fluidPerTick = parseOptionalFluid(json, "fluid_per_tick");
        String mask = json.has("mask") ? requireIdLike(json, "mask") : null;
        return new ProcessRecipeJson(id, ChipMachineKind.ETCHER, priority, disabled, ticks,
                input, output, 0.0D, 0.0D, null, fluidPerTick, mask,
                List.of(), List.of(), 0, null, neededMod);
    }

    private static ProcessRecipeJson parseAssembler(Identifier id, int priority, boolean disabled, int ticks,
                                                     @Nullable String neededMod, JsonObject json) {
        List<InputSpec> inputs = parseInputList(json, "inputs", true);
        List<OutputSpec> outputs = parseOutputList(json, "outputs");
        int pressure = json.has("pressure") ? json.get("pressure").getAsInt() : 0;
        if (pressure < 0 || pressure > 999) {
            throw new RecipeJsonException("pressure 必须在 0–999 之间：" + pressure);
        }
        FluidSpec fluid = parseOptionalFluid(json, "fluid");
        return new ProcessRecipeJson(id, ChipMachineKind.ASSEMBLER, priority, disabled, ticks,
                null, null, 0.0D, 0.0D, null, null, null,
                inputs, outputs, pressure, fluid, neededMod);
    }

    /** 物化成运行时配方；必须在注册表可用之后调用。 */
    public ProcessRecipe toRow() {
        return switch (kind) {
            case ARC_FURNACE -> new ProcessRecipe.ArcFurnace(id.getPath(),
                    new ItemStack(requireItem(input.item()), input.count()),
                    output == null ? ItemStack.EMPTY : new ItemStack(requireItem(output.item()), output.count()),
                    fluidOutput == null ? FluidStack.EMPTY : new FluidStack(requireFluid(fluidOutput.fluid()), fluidOutput.amount()),
                    ticks, temperature, temperatureDraw);
            case CUTTER -> new ProcessRecipe.Cutter(id.getPath(),
                    new ItemStack(requireItem(input.item()), input.count()),
                    new ItemStack(requireItem(output.item()), output.count()),
                    ticks,
                    fluidPerTick == null ? FluidStack.EMPTY
                            : new FluidStack(requireFluid(fluidPerTick.fluid()), fluidPerTick.amount()));
            case ETCHER -> new ProcessRecipe.Etcher(id.getPath(),
                    new ItemStack(requireItem(input.item()), input.count()),
                    new ItemStack(requireItem(output.item()), output.count()),
                    ticks,
                    fluidPerTick == null ? FluidStack.EMPTY
                            : new FluidStack(requireFluid(fluidPerTick.fluid()), fluidPerTick.amount()),
                    mask == null ? null : requireItem(mask));
            case ASSEMBLER -> new ProcessRecipe.Assembler(id.getPath(),
                    inputs.stream().map(spec -> new ItemStack(requireItem(spec.item()), spec.count())).toList(),
                    outputs.stream().map(spec -> new ItemStack(requireItem(spec.item()), spec.count())).toList(),
                    ticks, pressure,
                    fluid == null ? FluidStack.EMPTY : new FluidStack(requireFluid(fluid.fluid()), fluid.amount()));
        };
    }

    public JsonObject toJson() {
        JsonObject root = new JsonObject();
        root.addProperty("type", "process");
        root.addProperty("machine", kind.id());
        root.addProperty("priority", priority);
        if (disabled) {
            root.addProperty("disabled", true);
        }
        root.addProperty("ticks", ticks);
        switch (kind) {
            case ARC_FURNACE -> {
                root.addProperty("temperature", temperature);
                root.addProperty("temperature_draw", temperatureDraw);
                root.add("input", writeInput(input));
                JsonObject out = new JsonObject();
                if (output != null) {
                    out.addProperty("item", output.item());
                    out.addProperty("count", output.count());
                } else if (fluidOutput != null) {
                    out.addProperty("fluid", fluidOutput.fluid());
                    out.addProperty("amount", fluidOutput.amount());
                }
                root.add("output", out);
            }
            case CUTTER, ETCHER -> {
                root.add("input", writeInput(input));
                JsonObject out = new JsonObject();
                out.addProperty("item", output.item());
                out.addProperty("count", output.count());
                root.add("output", out);
                if (fluidPerTick != null) {
                    root.add("fluid_per_tick", writeFluid(fluidPerTick));
                }
                if (kind == ChipMachineKind.ETCHER && mask != null) {
                    root.addProperty("mask", mask);
                }
            }
            case ASSEMBLER -> {
                root.addProperty("pressure", pressure);
                JsonArray ins = new JsonArray();
                for (InputSpec spec : inputs) {
                    ins.add(writeInput(spec));
                }
                root.add("inputs", ins);
                JsonArray outs = new JsonArray();
                for (OutputSpec spec : outputs) {
                    JsonObject out = new JsonObject();
                    out.addProperty("item", spec.item());
                    out.addProperty("count", spec.count());
                    outs.add(out);
                }
                root.add("outputs", outs);
                if (fluid != null) {
                    root.add("fluid", writeFluid(fluid));
                }
            }
        }
        if (neededMod != null) {
            root.addProperty("needed_mod", neededMod);
        }
        return root;
    }

    // ------------------------------------------------------------------ 解析辅助

    private static InputSpec parseInput(JsonObject object) {
        return new InputSpec(requireIdLike(object, "item"), requireCount(object));
    }

    private static OutputSpec parseItemOutput(JsonObject object) {
        if (!object.has("item")) {
            throw new RecipeJsonException("output 必须包含 item");
        }
        return new OutputSpec(requireIdLike(object, "item"), requireCount(object));
    }

    private static List<InputSpec> parseInputList(JsonObject json, String key, boolean required) {
        if (!json.has(key)) {
            if (required) {
                throw new RecipeJsonException("缺少字段 " + key);
            }
            return List.of();
        }
        JsonElement element = json.get(key);
        if (!element.isJsonArray()) {
            throw new RecipeJsonException("字段 " + key + " 必须是数组");
        }
        JsonArray array = element.getAsJsonArray();
        if (array.isEmpty()) {
            throw new RecipeJsonException("字段 " + key + " 不能为空");
        }
        List<InputSpec> out = new ArrayList<>(array.size());
        for (JsonElement entry : array) {
            if (!entry.isJsonObject()) {
                throw new RecipeJsonException("字段 " + key + " 的元素必须是对象");
            }
            out.add(parseInput(entry.getAsJsonObject()));
        }
        return List.copyOf(out);
    }

    private static List<OutputSpec> parseOutputList(JsonObject json, String key) {
        if (!json.has(key)) {
            throw new RecipeJsonException("缺少字段 " + key);
        }
        JsonElement element = json.get(key);
        if (!element.isJsonArray()) {
            throw new RecipeJsonException("字段 " + key + " 必须是数组");
        }
        JsonArray array = element.getAsJsonArray();
        if (array.isEmpty()) {
            throw new RecipeJsonException("字段 " + key + " 不能为空");
        }
        List<OutputSpec> out = new ArrayList<>(array.size());
        for (JsonElement entry : array) {
            if (!entry.isJsonObject()) {
                throw new RecipeJsonException("字段 " + key + " 的元素必须是对象");
            }
            out.add(parseItemOutput(entry.getAsJsonObject()));
        }
        return List.copyOf(out);
    }

    @Nullable
    private static FluidSpec parseOptionalFluid(JsonObject json, String key) {
        if (!json.has(key)) {
            return null;
        }
        JsonObject object = requireObject(json, key);
        return parseFluidSpec(object, "amount");
    }

    private static FluidSpec parseFluidSpec(JsonObject object, String amountKey) {
        String fluid = requireIdLike(object, "fluid");
        if (!object.has(amountKey)) {
            throw new RecipeJsonException("缺少字段 " + amountKey);
        }
        int amount = object.get(amountKey).getAsInt();
        if (amount <= 0) {
            throw new RecipeJsonException(amountKey + " 必须为正数：" + amount);
        }
        return new FluidSpec(fluid, amount);
    }

    private static JsonObject writeInput(InputSpec spec) {
        JsonObject object = new JsonObject();
        object.addProperty("item", spec.item());
        object.addProperty("count", spec.count());
        return object;
    }

    private static JsonObject writeFluid(FluidSpec spec) {
        JsonObject object = new JsonObject();
        object.addProperty("fluid", spec.fluid());
        object.addProperty("amount", spec.amount());
        return object;
    }

    private static JsonObject requireObject(JsonObject object, String key) {
        if (!object.has(key) || !object.get(key).isJsonObject()) {
            throw new RecipeJsonException("缺少对象字段 " + key);
        }
        return object.getAsJsonObject(key);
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

    private static String requireIdLike(JsonObject object, String key) {
        String raw = requireString(object, key);
        parseId(raw);
        return raw;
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
        return BuiltInRegistries.ITEM.getOptional(parseId(raw))
                .orElseThrow(() -> new RecipeJsonException("未知物品：" + raw));
    }

    private static Fluid requireFluid(String raw) {
        return BuiltInRegistries.FLUID.getOptional(parseId(raw))
                .orElseThrow(() -> new RecipeJsonException("未知流体：" + raw));
    }
}
