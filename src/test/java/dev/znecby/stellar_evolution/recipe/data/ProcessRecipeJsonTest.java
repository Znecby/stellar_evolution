package dev.znecby.stellar_evolution.recipe.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.znecby.stellar_evolution.chip.ChipMachineKind;
import net.minecraft.resources.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** 工艺机配方 JSON 的离线解析 / 往返 / 校验规则。 */
class ProcessRecipeJsonTest {
    private static final Identifier ID = Identifier.fromNamespaceAndPath("stellar_evolution", "test_process");

    @Test
    @DisplayName("电弧炉：物品输出（烧结）与流体输出（熔融）均可解析并往返")
    void arcFurnaceRoundTrip() {
        JsonObject sinter = JsonParser.parseString("""
                {"type":"process","machine":"arc_furnace","ticks":400,
                 "temperature":1200,"temperature_draw":3.5,
                 "input":{"item":"minecraft:sand","count":2},
                 "output":{"item":"minecraft:glass","count":1}}
                """).getAsJsonObject();
        ProcessRecipeJson parsed = ProcessRecipeJson.parse(ID, sinter);
        assertEquals(ChipMachineKind.ARC_FURNACE, parsed.kind());
        assertEquals(400, parsed.ticks());
        assertEquals(1200.0D, parsed.temperature());
        assertEquals(3.5D, parsed.temperatureDraw());
        assertEquals(2, parsed.input().count());
        assertNotNull(parsed.output());
        assertNull(parsed.fluidOutput());
        ProcessRecipeJson again = ProcessRecipeJson.parse(ID, parsed.toJson());
        assertEquals(parsed, again);

        JsonObject melt = JsonParser.parseString("""
                {"type":"process","machine":"arc_furnace","ticks":600,
                 "temperature":1500,"temperature_draw":6,
                 "input":{"item":"minecraft:iron_ingot","count":1},
                 "output":{"fluid":"minecraft:lava","amount":250}}
                """).getAsJsonObject();
        ProcessRecipeJson molten = ProcessRecipeJson.parse(ID, melt);
        assertNull(molten.output());
        assertNotNull(molten.fluidOutput());
        assertEquals(250, molten.fluidOutput().amount());
        assertEquals(molten, ProcessRecipeJson.parse(ID, molten.toJson()));
    }

    @Test
    @DisplayName("切割机 / 蚀刻仪：fluid_per_tick、mask 与基础字段往返")
    void cutterAndEtcherRoundTrip() {
        JsonObject cutter = JsonParser.parseString("""
                {"type":"process","machine":"cutter","ticks":300,
                 "input":{"item":"minecraft:iron_ingot","count":1},
                 "output":{"item":"minecraft:iron_nugget","count":9},
                 "fluid_per_tick":{"fluid":"minecraft:water","amount":5}}
                """).getAsJsonObject();
        ProcessRecipeJson parsedCutter = ProcessRecipeJson.parse(ID, cutter);
        assertEquals(ChipMachineKind.CUTTER, parsedCutter.kind());
        assertEquals(5, parsedCutter.fluidPerTick().amount());
        assertEquals(parsedCutter, ProcessRecipeJson.parse(ID, parsedCutter.toJson()));

        JsonObject etcher = JsonParser.parseString("""
                {"type":"process","machine":"etcher","ticks":320,"mask":"minecraft:paper",
                 "input":{"item":"minecraft:iron_ingot","count":1},
                 "output":{"item":"minecraft:iron_nugget","count":9},
                 "fluid_per_tick":{"fluid":"minecraft:water","amount":2}}
                """).getAsJsonObject();
        ProcessRecipeJson parsedEtcher = ProcessRecipeJson.parse(ID, etcher);
        assertEquals(ChipMachineKind.ETCHER, parsedEtcher.kind());
        assertEquals("minecraft:paper", parsedEtcher.mask());
        assertEquals(parsedEtcher, ProcessRecipeJson.parse(ID, parsedEtcher.toJson()));
    }

    @Test
    @DisplayName("蚀刻仪产物概率：chance 可选（缺省 1）并往返；非法范围或非蚀刻仪写 chance 被拒绝")
    void etcherChance() {
        JsonObject base = JsonParser.parseString("""
                {"type":"process","machine":"etcher","ticks":200,"mask":"minecraft:red_stained_glass_pane",
                 "input":{"item":"stellar_evolution:silicon_wafer","count":1},
                 "output":{"item":"stellar_evolution:ilc_wafer","count":1},
                 "fluid_per_tick":{"fluid":"stellar_evolution:photoresist","amount":2}}
                """).getAsJsonObject();
        ProcessRecipeJson defaultChance = ProcessRecipeJson.parse(ID, base);
        assertEquals(1.0D, defaultChance.output().chance());
        assertFalse(defaultChance.toJson().getAsJsonObject("output").has("chance"));
        assertEquals(defaultChance, ProcessRecipeJson.parse(ID, defaultChance.toJson()));

        JsonObject withChance = JsonParser.parseString("""
                {"type":"process","machine":"etcher","ticks":200,"mask":"minecraft:red_stained_glass_pane",
                 "input":{"item":"stellar_evolution:silicon_wafer","count":1},
                 "output":{"item":"stellar_evolution:ilc_wafer","count":1,"chance":0.75},
                 "fluid_per_tick":{"fluid":"stellar_evolution:photoresist","amount":2}}
                """).getAsJsonObject();
        ProcessRecipeJson parsed = ProcessRecipeJson.parse(ID, withChance);
        assertEquals(0.75D, parsed.output().chance());
        assertEquals(0.75D, parsed.toJson().getAsJsonObject("output").get("chance").getAsDouble());
        assertEquals(parsed, ProcessRecipeJson.parse(ID, parsed.toJson()));

        JsonObject zero = base.deepCopy();
        zero.add("output", JsonParser.parseString(
                "{\"item\":\"stellar_evolution:ilc_wafer\",\"count\":1,\"chance\":0}"));
        assertThrows(RecipeJsonException.class, () -> ProcessRecipeJson.parse(ID, zero));
        JsonObject tooHigh = base.deepCopy();
        tooHigh.add("output", JsonParser.parseString(
                "{\"item\":\"stellar_evolution:ilc_wafer\",\"count\":1,\"chance\":1.5}"));
        assertThrows(RecipeJsonException.class, () -> ProcessRecipeJson.parse(ID, tooHigh));

        JsonObject cutterChance = JsonParser.parseString("""
                {"type":"process","machine":"cutter","ticks":200,
                 "input":{"item":"minecraft:iron_ingot","count":1},
                 "output":{"item":"minecraft:iron_nugget","count":9,"chance":0.5}}
                """).getAsJsonObject();
        assertThrows(RecipeJsonException.class, () -> ProcessRecipeJson.parse(ID, cutterChance));
        JsonObject arcChance = JsonParser.parseString("""
                {"type":"process","machine":"arc_furnace","ticks":200,"temperature":1200,
                 "input":{"item":"minecraft:sand","count":1},
                 "output":{"item":"minecraft:glass","count":1,"chance":0.5}}
                """).getAsJsonObject();
        assertThrows(RecipeJsonException.class, () -> ProcessRecipeJson.parse(ID, arcChance));
    }

    @Test
    @DisplayName("装配机：多输入/多输出、等压与整批流体往返")
    void assemblerRoundTrip() {
        JsonObject assembler = JsonParser.parseString("""
                {"type":"process","machine":"assembler","ticks":600,"pressure":3,
                 "inputs":[{"item":"minecraft:iron_ingot","count":2},{"item":"minecraft:gold_ingot","count":1}],
                 "outputs":[{"item":"minecraft:iron_block","count":1}],
                 "fluid":{"fluid":"minecraft:water","amount":500}}
                """).getAsJsonObject();
        ProcessRecipeJson parsed = ProcessRecipeJson.parse(ID, assembler);
        assertEquals(ChipMachineKind.ASSEMBLER, parsed.kind());
        assertEquals(3, parsed.pressure());
        assertEquals(2, parsed.inputs().size());
        assertEquals(1, parsed.outputs().size());
        assertEquals(500, parsed.fluid().amount());
        assertEquals(parsed, ProcessRecipeJson.parse(ID, parsed.toJson()));
    }

    @Test
    @DisplayName("切割机纯净度冷却水：coolant 解析 / 往返，拒绝与 fluid_per_tick 共存 / 数值非法 / 非切割机")
    void cutterCoolantRules() {
        JsonObject cutter = JsonParser.parseString("""
                {"type":"process","machine":"cutter","ticks":200,
                 "input":{"item":"stellar_evolution:single_crystal_silicon","count":1},
                 "output":{"item":"stellar_evolution:silicon_wafer","count":12},
                 "coolant":{"amount":2,"max_count":16}}
                """).getAsJsonObject();
        ProcessRecipeJson parsed = ProcessRecipeJson.parse(ID, cutter);
        assertNotNull(parsed.coolant());
        assertEquals(2, parsed.coolant().amount());
        assertEquals(16, parsed.coolant().maxCount());
        assertNull(parsed.fluidPerTick());
        assertEquals(parsed, ProcessRecipeJson.parse(ID, parsed.toJson()));

        JsonObject both = cutter.deepCopy();
        both.add("fluid_per_tick", JsonParser.parseString("{\"fluid\":\"minecraft:water\",\"amount\":2}"));
        assertThrows(RecipeJsonException.class, () -> ProcessRecipeJson.parse(ID, both));

        JsonObject tooSmall = cutter.deepCopy();
        tooSmall.add("coolant", JsonParser.parseString("{\"amount\":2,\"max_count\":8}"));
        assertThrows(RecipeJsonException.class, () -> ProcessRecipeJson.parse(ID, tooSmall));

        JsonObject zeroAmount = cutter.deepCopy();
        zeroAmount.add("coolant", JsonParser.parseString("{\"amount\":0,\"max_count\":16}"));
        assertThrows(RecipeJsonException.class, () -> ProcessRecipeJson.parse(ID, zeroAmount));

        JsonObject arcWithCoolant = JsonParser.parseString("""
                {"type":"process","machine":"arc_furnace","ticks":200,"temperature":1200,
                 "input":{"item":"minecraft:sand","count":1},"output":{"item":"minecraft:glass","count":1},
                 "coolant":{"amount":2,"max_count":16}}
                """).getAsJsonObject();
        assertThrows(RecipeJsonException.class, () -> ProcessRecipeJson.parse(ID, arcWithCoolant));
    }

    @Test
    @DisplayName("芯片线热流率：缺省取机种默认值，显式 min_flow_rate / base_flow_rate 覆盖并往返")
    void flowRateDefaultsAndOverrides() {
        JsonObject minimal = JsonParser.parseString("""
                {"type":"process","machine":"arc_furnace","ticks":6000,"temperature":2200,"temperature_draw":6,
                 "input":{"item":"minecraft:sand","count":32},"output":{"item":"minecraft:glass","count":1}}
                """).getAsJsonObject();
        ProcessRecipeJson arc = ProcessRecipeJson.parse(ID, minimal);
        assertEquals(2048.0D, arc.minFlowRate());
        assertEquals(2048.0D, arc.baseFlowRate());
        assertEquals(arc, ProcessRecipeJson.parse(ID, arc.toJson()));

        JsonObject cutter = JsonParser.parseString("""
                {"type":"process","machine":"cutter","ticks":200,"min_flow_rate":512,"base_flow_rate":4096,
                 "input":{"item":"minecraft:iron_ingot","count":1},"output":{"item":"minecraft:iron_nugget","count":9}}
                """).getAsJsonObject();
        ProcessRecipeJson c = ProcessRecipeJson.parse(ID, cutter);
        assertEquals(512.0D, c.minFlowRate());
        assertEquals(4096.0D, c.baseFlowRate());
        assertEquals(c, ProcessRecipeJson.parse(ID, c.toJson()));
        assertTrue(c.toJson().has("min_flow_rate"));
        assertTrue(c.toJson().has("base_flow_rate"));

        JsonObject badMin = cutter.deepCopy();
        badMin.addProperty("min_flow_rate", -1);
        assertThrows(RecipeJsonException.class, () -> ProcessRecipeJson.parse(ID, badMin));
        JsonObject badBase = cutter.deepCopy();
        badBase.addProperty("base_flow_rate", 0);
        assertThrows(RecipeJsonException.class, () -> ProcessRecipeJson.parse(ID, badBase));
    }

    @Test
    @DisplayName("装配机标签原料：item 代表 + tag 解析并往返；非装配机输入或产物写 tag 被拒绝")
    void assemblerTagInput() {
        JsonObject graphite = JsonParser.parseString("""
                {"type":"process","machine":"assembler","ticks":240,"pressure":0,
                 "inputs":[{"item":"stellar_evolution:coal_dust","tag":"stellar_evolution:carbon_dusts","count":4},
                           {"item":"stellar_evolution:copper_wire","count":4}],
                 "outputs":[{"item":"stellar_evolution:graphite_electrode","count":1}]}
                """).getAsJsonObject();
        ProcessRecipeJson parsed = ProcessRecipeJson.parse(ID, graphite);
        assertEquals("stellar_evolution:carbon_dusts", parsed.inputs().get(0).tag());
        assertNull(parsed.inputs().get(1).tag());
        assertEquals(parsed, ProcessRecipeJson.parse(ID, parsed.toJson()));
        assertTrue(parsed.toJson().getAsJsonArray("inputs").get(0).getAsJsonObject().has("tag"));

        JsonObject arcTag = JsonParser.parseString("""
                {"type":"process","machine":"arc_furnace","ticks":200,"temperature":1200,
                 "input":{"item":"minecraft:sand","tag":"minecraft:logs","count":1},
                 "output":{"item":"minecraft:glass","count":1}}
                """).getAsJsonObject();
        assertThrows(RecipeJsonException.class, () -> ProcessRecipeJson.parse(ID, arcTag));

        JsonObject outputTag = JsonParser.parseString("""
                {"type":"process","machine":"assembler","inputs":[{"item":"minecraft:sand","count":1}],
                 "outputs":[{"item":"minecraft:glass","tag":"minecraft:logs","count":1}]}
                """).getAsJsonObject();
        assertThrows(RecipeJsonException.class, () -> ProcessRecipeJson.parse(ID, outputTag));
    }

    @Test
    @DisplayName("非法配方：未知机种 / 缺温度 / 压力越界 / 空输入列表 / 缺输出均拒绝")
    void invalidRecipesRejected() {
        assertThrows(RecipeJsonException.class, () -> ProcessRecipeJson.parse(ID,
                JsonParser.parseString("{\"type\":\"process\",\"machine\":\"unknown\"}").getAsJsonObject()));
        assertThrows(RecipeJsonException.class, () -> ProcessRecipeJson.parse(ID,
                JsonParser.parseString("""
                        {"type":"process","machine":"arc_furnace",
                         "input":{"item":"minecraft:sand"},"output":{"item":"minecraft:glass"}}
                        """).getAsJsonObject()));
        assertThrows(RecipeJsonException.class, () -> ProcessRecipeJson.parse(ID,
                JsonParser.parseString("""
                        {"type":"process","machine":"assembler","pressure":1000,
                         "inputs":[{"item":"minecraft:sand"}],"outputs":[{"item":"minecraft:glass"}]}
                        """).getAsJsonObject()));
        assertThrows(RecipeJsonException.class, () -> ProcessRecipeJson.parse(ID,
                JsonParser.parseString("""
                        {"type":"process","machine":"assembler","inputs":[],
                         "outputs":[{"item":"minecraft:glass"}]}
                        """).getAsJsonObject()));
        assertThrows(RecipeJsonException.class, () -> ProcessRecipeJson.parse(ID,
                JsonParser.parseString("""
                        {"type":"process","machine":"cutter","input":{"item":"minecraft:iron_ingot"}}
                        """).getAsJsonObject()));
    }

    @Test
    @DisplayName("空快照可用：未提供任何配方时机器读取到空列表")
    void emptySnapshotIsSafe() {
        ProcessRecipeData.Snapshot snapshot = ProcessRecipeData.build(java.util.List.of(), java.util.List.of());
        assertEquals(0, snapshot.loaded());
        assertTrue(snapshot.recipes(ChipMachineKind.ARC_FURNACE).isEmpty());
        assertTrue(snapshot.errors().isEmpty());
        assertFalse(snapshot.parseErrors().iterator().hasNext());
    }
}
