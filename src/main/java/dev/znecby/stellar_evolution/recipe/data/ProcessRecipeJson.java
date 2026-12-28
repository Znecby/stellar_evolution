package dev.znecby.stellar_evolution.recipe.data;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.znecby.stellar_evolution.chip.ChipMachineKind;
import dev.znecby.stellar_evolution.chip.ProcessRecipe;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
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
 *   "input":{"item":"...","count":1}, "output":{"item":"...","count":6},
 *   "coolant":{"amount":2,"max_count":8} }              // 四档纯净度冷却水（超纯必出且最多 / 去离子必出标准 / 蒸馏 50% / 水 10%）
 * 或旧式指定单一流体（与 coolant 互斥）：
 *   "fluid_per_tick":{"fluid":"minecraft:water","amount":5}
 *
 * 蚀刻仪：
 * { "type":"process", "machine":"etcher", "priority":1000, "ticks":300,
 *   "mask":"stellar_evolution:...", "input":{"item":"...","count":1},
 *   "output":{"item":"...","count":1,"chance":0.75},      // chance 可选 (0,1]，缺省 1
 *   "fluid_per_tick":{"fluid":"...","amount":2} }
 *
 * 装配机：
 * { "type":"process", "machine":"assembler", "priority":1000, "ticks":600, "pressure":0,
 *   "inputs":[{"item":"...","count":1}], "outputs":[{"item":"...","count":1}],
 *   "fluid":{"fluid":"...","amount":500} }
 * </pre>
 *
 * <p>所有机种通用可选字段：{@code min_flow_rate}（最低网络热流率，缺省取机种默认值）、
 * {@code base_flow_rate}（1× 速度所需热流率，缺省取机种默认值）。
 *
 * <p>本记录只实现解析 / 往返 / 物化与服务器·客户端快照；具体配方条目全部在数据包 JSON 中。
 */
public record ProcessRecipeJson(
        Identifier id,
        ChipMachineKind kind,
        int priority,
        boolean disabled,
        int ticks,
        double minFlowRate,
        double baseFlowRate,
        @Nullable InputSpec input,
        @Nullable OutputSpec output,
        double temperature,
        double temperatureDraw,
        @Nullable FluidSpec fluidOutput,
        @Nullable FluidSpec fluidPerTick,
        @Nullable CoolantSpec coolant,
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

    /** 物品原料：{@code tag} 仅装配机输入可用（{@code item} 作 JEI 展示代表）。 */
    public record InputSpec(String item, int count, @Nullable String tag) {
        public InputSpec(String item, int count) {
            this(item, count, null);
        }
    }

    /** 物品产物：{@code chance} 目前仅蚀刻仪支持（缺省 1，表示必出）。 */
    public record OutputSpec(String item, int count, double chance) {
        public OutputSpec(String item, int count) {
            this(item, count, 1.0D);
        }
    }

    public record FluidSpec(String fluid, int amount) {}

    /** 切割机纯净度冷却水：每刻消耗量 + 超纯水档最高产量。 */
    public record CoolantSpec(int amount, int maxCount) {}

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
            if (kind != ChipMachineKind.CUTTER && json.has("coolant")) {
                throw new RecipeJsonException("coolant 只对切割机有效，machine=" + kind.id());
            }
            double minFlowRate = json.has("min_flow_rate")
                    ? json.get("min_flow_rate").getAsDouble() : kind.defaultMinFlowRate();
            if (minFlowRate < 0.0D) {
                throw new RecipeJsonException("min_flow_rate 不能为负：" + minFlowRate);
            }
            double baseFlowRate = json.has("base_flow_rate")
                    ? json.get("base_flow_rate").getAsDouble() : kind.baseFlowRate();
            if (baseFlowRate <= 0.0D) {
                throw new RecipeJsonException("base_flow_rate 必须为正数：" + baseFlowRate);
            }

            return switch (kind) {
                case ARC_FURNACE -> parseArcFurnace(id, priority, disabled, ticks, minFlowRate, baseFlowRate,
                        neededMod, json);
                case CUTTER -> parseCutter(id, priority, disabled, ticks, minFlowRate, baseFlowRate,
                        neededMod, json);
                case ETCHER -> parseEtcher(id, priority, disabled, ticks, minFlowRate, baseFlowRate,
                        neededMod, json);
                case ASSEMBLER -> parseAssembler(id, priority, disabled, ticks, minFlowRate, baseFlowRate,
                        neededMod, json);
            };
        } catch (RecipeJsonException e) {
            throw e;
        } catch (RuntimeException e) {
            throw new RecipeJsonException("解析失败：" + e.getMessage(), e);
        }
    }

    private static ProcessRecipeJson parseArcFurnace(Identifier id, int priority, boolean disabled, int ticks,
                                                      double minFlowRate, double baseFlowRate,
                                                      @Nullable String neededMod, JsonObject json) {
        InputSpec input = null;
        List<InputSpec> inputs = List.of();
        if (json.has("inputs")) {
            if (json.has("input")) {
                throw new RecipeJsonException("input 与 inputs 不能同时存在");
            }
            inputs = parseArcInputs(json);
        } else {
            input = parseInput(requireObject(json, "input"), false);
        }
        JsonObject output = requireObject(json, "output");
        OutputSpec itemOutput = null;
        FluidSpec fluidOutput = null;
        if (output.has("item")) {
            if (output.has("chance")) {
                throw new RecipeJsonException("chance 只对蚀刻仪产物有效");
            }
            itemOutput = new OutputSpec(requireIdLike(output, "item"), requireCount(output));
        } else if (output.has("fluid")) {
            fluidOutput = parseFluidSpec(output, "amount");
        } else {
            throw new RecipeJsonException("电弧炉 output 必须包含 item 或 fluid");
        }
        FluidSpec fluidInput = parseOptionalFluid(json, "fluid");
        if (fluidInput != null && fluidOutput == null) {
            throw new RecipeJsonException("fluid 输入只对熔融模式配方（输出流体）有效");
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
                minFlowRate, baseFlowRate,
                input, itemOutput, temperature, draw, fluidOutput, null, null, null,
                inputs, List.of(), 0, fluidInput, neededMod);
    }

    /** 电弧炉多格物品输入：不允许标签（标签只对装配机有意义）。 */
    private static List<InputSpec> parseArcInputs(JsonObject json) {
        JsonElement element = json.get("inputs");
        if (!element.isJsonArray()) {
            throw new RecipeJsonException("字段 inputs 必须是数组");
        }
        JsonArray array = element.getAsJsonArray();
        if (array.isEmpty()) {
            throw new RecipeJsonException("字段 inputs 不能为空");
        }
        List<InputSpec> out = new ArrayList<>(array.size());
        for (JsonElement entry : array) {
            if (!entry.isJsonObject()) {
                throw new RecipeJsonException("字段 inputs 的元素必须是对象");
            }
            out.add(parseInput(entry.getAsJsonObject(), false));
        }
        return List.copyOf(out);
    }

    private static ProcessRecipeJson parseCutter(Identifier id, int priority, boolean disabled, int ticks,
                                                  double minFlowRate, double baseFlowRate,
                                                  @Nullable String neededMod, JsonObject json) {
        InputSpec input = parseInput(requireObject(json, "input"), false);
        OutputSpec output = parseItemOutput(requireObject(json, "output"), false);
        CoolantSpec coolant = parseCoolant(json, output);
        FluidSpec fluidPerTick = parseOptionalFluid(json, "fluid_per_tick");
        if (coolant != null && fluidPerTick != null) {
            throw new RecipeJsonException("coolant 与 fluid_per_tick 不能同时存在");
        }
        return new ProcessRecipeJson(id, ChipMachineKind.CUTTER, priority, disabled, ticks,
                minFlowRate, baseFlowRate,
                input, output, 0.0D, 0.0D, null, fluidPerTick, coolant, null,
                List.of(), List.of(), 0, null, neededMod);
    }

    private static ProcessRecipeJson parseEtcher(Identifier id, int priority, boolean disabled, int ticks,
                                                  double minFlowRate, double baseFlowRate,
                                                  @Nullable String neededMod, JsonObject json) {
        InputSpec input = parseInput(requireObject(json, "input"), false);
        OutputSpec output = parseItemOutput(requireObject(json, "output"), true);
        FluidSpec fluidPerTick = parseOptionalFluid(json, "fluid_per_tick");
        String mask = json.has("mask") ? requireIdLike(json, "mask") : null;
        return new ProcessRecipeJson(id, ChipMachineKind.ETCHER, priority, disabled, ticks,
                minFlowRate, baseFlowRate,
                input, output, 0.0D, 0.0D, null, fluidPerTick, null, mask,
                List.of(), List.of(), 0, null, neededMod);
    }

    private static ProcessRecipeJson parseAssembler(Identifier id, int priority, boolean disabled, int ticks,
                                                     double minFlowRate, double baseFlowRate,
                                                     @Nullable String neededMod, JsonObject json) {
        List<InputSpec> inputs = parseInputList(json, "inputs", true);
        List<OutputSpec> outputs = parseOutputList(json, "outputs");
        int pressure = json.has("pressure") ? json.get("pressure").getAsInt() : 0;
        if (pressure < 0 || pressure > 999) {
            throw new RecipeJsonException("pressure 必须在 0–999 之间：" + pressure);
        }
        FluidSpec fluid = parseOptionalFluid(json, "fluid");
        return new ProcessRecipeJson(id, ChipMachineKind.ASSEMBLER, priority, disabled, ticks,
                minFlowRate, baseFlowRate,
                null, null, 0.0D, 0.0D, null, null, null, null,
                inputs, outputs, pressure, fluid, neededMod);
    }

    /** 物化成运行时配方；必须在注册表可用之后调用。 */
    public ProcessRecipe toRow() {
        return switch (kind) {
            case ARC_FURNACE -> new ProcessRecipe.ArcFurnace(id.getPath(),
                    (inputs.isEmpty() ? List.of(input) : inputs).stream()
                            .map(spec -> new ItemStack(requireItem(spec.item()), spec.count())).toList(),
                    fluid == null ? FluidStack.EMPTY : new FluidStack(requireFluid(fluid.fluid()), fluid.amount()),
                    output == null ? ItemStack.EMPTY : new ItemStack(requireItem(output.item()), output.count()),
                    fluidOutput == null ? FluidStack.EMPTY : new FluidStack(requireFluid(fluidOutput.fluid()), fluidOutput.amount()),
                    ticks, temperature, temperatureDraw, minFlowRate, baseFlowRate);
            case CUTTER -> new ProcessRecipe.Cutter(id.getPath(),
                    new ItemStack(requireItem(input.item()), input.count()),
                    new ItemStack(requireItem(output.item()), output.count()),
                    ticks,
                    fluidPerTick == null ? FluidStack.EMPTY
                            : new FluidStack(requireFluid(fluidPerTick.fluid()), fluidPerTick.amount()),
                    coolant == null ? null
                            : new ProcessRecipe.Cutter.Coolant(coolant.amount(), coolant.maxCount()),
                    minFlowRate, baseFlowRate);
            case ETCHER -> new ProcessRecipe.Etcher(id.getPath(),
                    new ItemStack(requireItem(input.item()), input.count()),
                    new ItemStack(requireItem(output.item()), output.count()),
                    ticks,
                    fluidPerTick == null ? FluidStack.EMPTY
                            : new FluidStack(requireFluid(fluidPerTick.fluid()), fluidPerTick.amount()),
                    mask == null ? null : requireItem(mask), output.chance(),
                    minFlowRate, baseFlowRate);
            case ASSEMBLER -> new ProcessRecipe.Assembler(id.getPath(),
                    inputs.stream().map(spec -> new ProcessRecipe.Assembler.Input(
                            new ItemStack(requireItem(spec.item()), spec.count()),
                            spec.tag() == null ? null : TagKey.create(Registries.ITEM, parseId(spec.tag())))).toList(),
                    outputs.stream().map(spec -> new ItemStack(requireItem(spec.item()), spec.count())).toList(),
                    ticks, pressure,
                    fluid == null ? FluidStack.EMPTY : new FluidStack(requireFluid(fluid.fluid()), fluid.amount()),
                    minFlowRate, baseFlowRate);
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
        root.addProperty("min_flow_rate", minFlowRate);
        root.addProperty("base_flow_rate", baseFlowRate);
        switch (kind) {
            case ARC_FURNACE -> {
                root.addProperty("temperature", temperature);
                root.addProperty("temperature_draw", temperatureDraw);
                if (inputs.isEmpty()) {
                    root.add("input", writeInput(input));
                } else {
                    JsonArray ins = new JsonArray();
                    for (InputSpec spec : inputs) {
                        ins.add(writeInput(spec));
                    }
                    root.add("inputs", ins);
                }
                if (fluid != null) {
                    root.add("fluid", writeFluid(fluid));
                }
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
                if (kind == ChipMachineKind.ETCHER && output.chance() < 1.0D) {
                    out.addProperty("chance", output.chance());
                }
                root.add("output", out);
                if (fluidPerTick != null) {
                    root.add("fluid_per_tick", writeFluid(fluidPerTick));
                }
                if (kind == ChipMachineKind.CUTTER && coolant != null) {
                    JsonObject cool = new JsonObject();
                    cool.addProperty("amount", coolant.amount());
                    cool.addProperty("max_count", coolant.maxCount());
                    root.add("coolant", cool);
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

    private static InputSpec parseInput(JsonObject object, boolean allowTag) {
        String item = requireIdLike(object, "item");
        int count = requireCount(object);
        String tag = null;
        if (object.has("tag")) {
            if (!allowTag) {
                throw new RecipeJsonException("tag 只对装配机多原料输入有意义");
            }
            tag = requireIdLike(object, "tag");
        }
        return new InputSpec(item, count, tag);
    }

    private static OutputSpec parseItemOutput(JsonObject object, boolean allowChance) {
        if (!object.has("item")) {
            throw new RecipeJsonException("output 必须包含 item");
        }
        if (object.has("tag")) {
            throw new RecipeJsonException("tag 只对输入有意义");
        }
        double chance = 1.0D;
        if (object.has("chance")) {
            if (!allowChance) {
                throw new RecipeJsonException("chance 只对蚀刻仪产物有效");
            }
            chance = object.get("chance").getAsDouble();
            if (chance <= 0.0D || chance > 1.0D) {
                throw new RecipeJsonException("chance 必须在 (0, 1] 内：" + chance);
            }
        }
        return new OutputSpec(requireIdLike(object, "item"), requireCount(object), chance);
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
            out.add(parseInput(entry.getAsJsonObject(), true));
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
            out.add(parseItemOutput(entry.getAsJsonObject(), false));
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

    @Nullable
    private static CoolantSpec parseCoolant(JsonObject json, OutputSpec output) {
        if (!json.has("coolant")) {
            return null;
        }
        JsonObject object = requireObject(json, "coolant");
        if (!object.has("amount") || !object.has("max_count")) {
            throw new RecipeJsonException("coolant 需要 amount 与 max_count");
        }
        int amount = object.get("amount").getAsInt();
        int maxCount = object.get("max_count").getAsInt();
        if (amount <= 0) {
            throw new RecipeJsonException("coolant.amount 必须为正数：" + amount);
        }
        if (maxCount < output.count()) {
            throw new RecipeJsonException("coolant.max_count 不能小于 output.count：" + maxCount + " < " + output.count());
        }
        return new CoolantSpec(amount, maxCount);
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
        if (spec.tag() != null) {
            object.addProperty("tag", spec.tag());
        }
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
