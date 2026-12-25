package dev.znecby.stellar_evolution.recipe.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.stream.Stream;
import net.minecraft.resources.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * 数据包配方文件的<strong>离线校验</strong>（CI / 单测环境，不需要启动游戏）：
 * <ol>
 *   <li>八个家族的每个 JSON 都能被对应解析器解析；</li>
 *   <li>解析后再序列化、再解析一次仍成功（纯数据可往返）；</li>
 *   <li>{@code type} 与目录名一致；</li>
 *   <li>所有 id 形态的字段（item / fluid / tag / catalyst / mold / stream）都是合法 {@link Identifier}。</li>
 * </ol>
 * 注册表里「物品 / 流体是否真的存在」只能在游戏内验证：专用服务器启动日志的
 * 「X 条生效，0 条错误」就是那一层（见 {@code docs/design/配方全量数据化方案.md}）。
 */
class RecipeJsonFilesTest {
    private static final Path ROOT = Path.of("src/main/resources/data/stellar_evolution/recipe_data");

    /** 值为「注册名」的字段（离线只能验语法，验不了注册表里有没有）。 */
    private static final Set<String> ID_KEYS =
            Set.of("item", "fluid", "tag", "catalyst", "mold", "stream", "stream_output");

    private static Map<String, BiFunction<Identifier, JsonObject, Object>> parsers() {
        Map<String, BiFunction<Identifier, JsonObject, Object>> map = new LinkedHashMap<>();
        map.put("petro", PetroRecipeJson::parse);
        map.put("bio", BioRecipeJson::parse);
        map.put("fission", FissionRecipeJson::parse);
        map.put("beam", BeamRecipeJson::parse);
        map.put("cyclotron", CyclotronRecipeJson::parse);
        map.put("welding", WeldingRecipeJson::parse);
        map.put("hot_chamber", HotChamberRecipeJson::parse);
        map.put("machine", MachineRecipeJson::parse);
        map.put("process", ProcessRecipeJson::parse);
        return map;
    }

    @Test
    @DisplayName("生化标签输入：item + tag 解析并往返；产物写 tag 被拒绝")
    void bioTagInputRoundTrip() {
        Identifier id = Identifier.fromNamespaceAndPath("stellar_evolution", "test_bio_tag");
        JsonObject root = JsonParser.parseString("""
                {"type":"bio","machine":"bioreaction","ticks":160,
                 "inputs":{"items":[
                   {"item":"stellar_evolution:quartz_dust","count":3},
                   {"item":"stellar_evolution:coal_dust","tag":"stellar_evolution:carbon_dusts","count":2}]},
                 "outputs":{"items":[{"item":"stellar_evolution:silicon_dust","count":2}]}}
                """).getAsJsonObject();
        BioRecipeJson parsed = BioRecipeJson.parse(id, root);
        assertEquals("stellar_evolution:carbon_dusts", parsed.itemIns().get(1).tag());
        BioRecipeJson again = BioRecipeJson.parse(id, parsed.toJson());
        assertEquals("stellar_evolution:carbon_dusts", again.itemIns().get(1).tag());
        assertEquals(parsed, again);

        JsonObject outputTag = JsonParser.parseString("""
                {"type":"bio","machine":"bioreaction",
                 "inputs":{"items":[{"item":"stellar_evolution:quartz_dust","count":1}]},
                 "outputs":{"items":[{"item":"stellar_evolution:silicon_dust","tag":"minecraft:logs","count":1}]}}
                """).getAsJsonObject();
        assertThrows(RecipeJsonException.class, () -> BioRecipeJson.parse(id, outputTag));
    }

    @Test
    @DisplayName("八个家族的配方 JSON 全部可解析、可往返，且 id 字段语法合法")
    void everyRecipeFileParsesAndRoundTrips() throws IOException {
        int total = 0;
        for (Map.Entry<String, BiFunction<Identifier, JsonObject, Object>> family : parsers().entrySet()) {
            Path dir = ROOT.resolve(family.getKey());
            assertTrue(Files.isDirectory(dir), "缺少配方目录：" + dir.toAbsolutePath());
            List<Path> files;
            try (Stream<Path> stream = Files.list(dir)) {
                files = stream.filter(path -> path.toString().endsWith(".json")).sorted().toList();
            }
            assertFalse(files.isEmpty(), "配方目录为空：" + dir);

            for (Path file : files) {
                String name = file.getFileName().toString();
                Identifier id = Identifier.fromNamespaceAndPath("stellar_evolution",
                        name.substring(0, name.length() - ".json".length()));
                JsonObject root = read(file);
                assertEquals(family.getKey(), root.get("type").getAsString(), "type 与目录不一致：" + file);

                Object parsed = family.getValue().apply(id, root);
                assertNotNull(parsed);
                assertValidIds(root, file.toString());

                JsonObject encoded = encode(parsed);
                family.getValue().apply(id, encoded);   // 再解析一次：序列化结果必须仍合法
                total++;
            }
        }
        assertTrue(total > 0, "没有扫描到任何配方文件");
    }

    @Test
    @DisplayName("造石机 fluids：默认水+岩浆、允许自定义 1–2 种不同流体、拒绝 3 种/重复/非造石机")
    void stoneGeneratorFluidRules() {
        Identifier id = Identifier.fromNamespaceAndPath("stellar_evolution", "test_stone_generator");
        JsonObject base = JsonParser.parseString("""
                {"type":"machine","machine":"stone_generator",
                 "input":{"item":"minecraft:stone","count":1},
                 "output":{"item":"minecraft:stone","count":1}}
                """).getAsJsonObject();
        assertEquals(List.of("minecraft:water", "minecraft:lava"), MachineRecipeJson.parse(id, base).fluids());

        JsonObject one = base.deepCopy();
        one.add("fluids", JsonParser.parseString("[\"minecraft:lava\"]"));
        assertEquals(List.of("minecraft:lava"), MachineRecipeJson.parse(id, one).fluids());

        JsonObject two = base.deepCopy();
        two.add("fluids", JsonParser.parseString("[\"mod:custom_a\",\"mod:custom_b\"]"));
        MachineRecipeJson parsedTwo = MachineRecipeJson.parse(id, two);
        assertEquals(List.of("mod:custom_a", "mod:custom_b"), parsedTwo.fluids());
        assertEquals(parsedTwo.fluids(), MachineRecipeJson.parse(id, parsedTwo.toJson()).fluids());

        JsonObject three = base.deepCopy();
        three.add("fluids", JsonParser.parseString("[\"mod:a\",\"mod:b\",\"mod:c\"]"));
        assertThrows(RecipeJsonException.class, () -> MachineRecipeJson.parse(id, three));

        JsonObject duplicate = base.deepCopy();
        duplicate.add("fluids", JsonParser.parseString("[\"minecraft:water\",\"minecraft:water\"]"));
        assertThrows(RecipeJsonException.class, () -> MachineRecipeJson.parse(id, duplicate));

        JsonObject crusherWithFluids = JsonParser.parseString("""
                {"type":"machine","machine":"crusher",
                 "input":{"item":"minecraft:stone","count":1},
                 "output":{"item":"minecraft:cobblestone","count":1},
                 "fluids":["minecraft:water"]}
                """).getAsJsonObject();
        assertThrows(RecipeJsonException.class, () -> MachineRecipeJson.parse(id, crusherWithFluids));
    }

    private static JsonObject read(Path file) throws IOException {
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        }
    }

    /** 各家族的序列化入口（保证编码器与解析器口径一致）。 */
    private static JsonObject encode(Object parsed) {
        return switch (parsed) {
            case PetroRecipeJson json -> json.toJson();
            case BioRecipeJson json -> json.toJson();
            case FissionRecipeJson json -> json.toJson();
            case BeamRecipeJson json -> json.toJson();
            case CyclotronRecipeJson json -> json.toJson();
            case WeldingRecipeJson json -> json.toJson();
            case HotChamberRecipeJson json -> json.toJson();
            case MachineRecipeJson json -> json.toJson();
            case ProcessRecipeJson json -> json.toJson();
            default -> throw new IllegalStateException("未知配方类型：" + parsed.getClass());
        };
    }

    private static void assertValidIds(JsonElement element, String where) {
        if (element.isJsonArray()) {
            for (JsonElement child : element.getAsJsonArray()) {
                assertValidIds(child, where);
            }
        } else if (element.isJsonObject()) {
            for (Map.Entry<String, JsonElement> entry : element.getAsJsonObject().entrySet()) {
                String key = entry.getKey();
                JsonElement value = entry.getValue();
                if (ID_KEYS.contains(key) && value.isJsonPrimitive()) {
                    String raw = value.getAsString();
                    assertNotNull(Identifier.tryParse(raw), where + " 的 " + key + " 不是合法 id：" + raw);
                } else {
                    assertValidIds(value, where);
                }
            }
        }
    }
}
