package dev.znecby.stellar_evolution.lang;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.TreeSet;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * 语言文件一致性：中英两份 {@code lang/*.json} 的键集合必须完全一致，且没有空值。
 *
 * <p>历史上漏翻 / 改名只改一份的情况会在游戏里表现为「英文界面出现中文原文」或干脆显示键名，
 * 这里把它变成构建期就能发现的失败（CI 的 {@code runUnitTests} 会跑到）。
 */
class LangKeysTest {
    private static final String LANG_PATH = "/assets/stellar_evolution/lang/%s.json";

    @Test
    @DisplayName("中英语言键集合完全一致，且没有空值")
    void englishAndChineseKeysMatch() throws IOException {
        JsonObject english = read("en_us");
        JsonObject chinese = read("zh_cn");

        assertEquals(new TreeSet<>(english.keySet()), new TreeSet<>(chinese.keySet()),
                "中英语言文件的键不一致（左 = en_us，右 = zh_cn）");

        assertNoBlankValues("en_us", english);
        assertNoBlankValues("zh_cn", chinese);
        assertTrue(english.size() > 0, "en_us 语言文件不应为空");
    }

    private static JsonObject read(String locale) throws IOException {
        String path = LANG_PATH.formatted(locale);
        try (InputStream stream = LangKeysTest.class.getResourceAsStream(path)) {
            assertNotNull(stream, "找不到语言文件：" + path);
            JsonElement root = JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8));
            return root.getAsJsonObject();
        }
    }

    private static void assertNoBlankValues(String locale, JsonObject lang) {
        Set<String> blank = new TreeSet<>();
        for (String key : lang.keySet()) {
            JsonElement value = lang.get(key);
            if (!value.isJsonPrimitive() || value.getAsString().isBlank()) {
                blank.add(key);
            }
        }
        assertTrue(blank.isEmpty(), locale + " 里有空值 / 非字符串值的键：" + blank);
    }
}
