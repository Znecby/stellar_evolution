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
