package dev.znecby.stellar_evolution.recipe.data;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.znecby.stellar_evolution.StellarEvolution;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.BiFunction;
import net.minecraft.resources.Identifier;
import net.neoforged.fml.ModList;
import net.neoforged.neoforgespi.language.IModFileInfo;
import org.jetbrains.annotations.Nullable;

/**
 * 从<strong>模组自身</strong>读取内置配方 JSON（不经过资源包 / 数据包管理器）。
 *
 * <p>为什么需要它：客户端的 {@code AddClientReloadListenersEvent} 跑在
 * {@code PackType.CLIENT_RESOURCES} 的资源管理器上，<strong>看不到 {@code data/} 目录</strong> ——
 * 只靠「客户端资源包」加载器，客户端快照会永远是 0 条（JEI 就空了）。
 * 所以加载器在资源管理器里一个文件都没扫到时，回退到模组 jar 内的
 * {@code data/stellar_evolution/<family>/*.json}。
 *
 * <p>服务端不受影响：数据包资源管理器正常能扫到 {@code data/}，不会走到这里。
 * 多人服务器上客户端 JEI 展示的是<strong>模组内置</strong>配方（服务端数据包覆盖只在单人 / 集成服务器一致）。
 */
final class BuiltInRecipeFiles {

    /** 读取并解析一个家族的内置 JSON；任何读取 / 解析失败都进 {@code errors}，不抛异常。 */
    static <T> List<T> parse(String directory, BiFunction<Identifier, JsonObject, T> parser, List<String> errors) {
        List<Entry> entries = read(directory, errors);
        List<T> parsed = new ArrayList<>(entries.size());
        for (Entry entry : entries) {
            try {
                parsed.add(parser.apply(entry.id(), entry.json()));
            } catch (RuntimeException e) {
                errors.add(entry.id() + ": " + e.getMessage());
            }
        }
        return parsed;
    }

    private static List<Entry> read(String directory, List<String> errors) {
        IModFileInfo info = modFile();
        if (info == null) {
            errors.add("内置配方：找不到模组文件（ModList 尚未初始化）");
            return List.of();
        }
        String root = "data/" + StellarEvolution.MOD_ID + "/" + directory;
        List<Entry> entries = new ArrayList<>();
        try {
            info.getFile().getContents().visitContent(root, (path, resource) -> {
                if (!path.endsWith(".json")) {
                    return;
                }
                String name = path.substring(path.lastIndexOf('/') + 1);
                Identifier id = Identifier.tryParse(
                        StellarEvolution.MOD_ID + ":" + name.substring(0, name.length() - ".json".length()));
                if (id == null) {
                    errors.add("内置配方：非法文件名 " + path);
                    return;
                }
                try (BufferedReader reader = resource.bufferedReader()) {
                    entries.add(new Entry(id, JsonParser.parseReader(reader).getAsJsonObject(), path));
                } catch (IOException | RuntimeException e) {
                    errors.add(path + ": " + e.getMessage());
                }
            });
        } catch (RuntimeException e) {
            errors.add("内置配方：" + root + " 读取失败：" + e.getMessage());
            return List.of();
        }
        entries.sort(Comparator.comparing(Entry::path));
        return entries;
    }

    @Nullable
    private static IModFileInfo modFile() {
        try {
            return ModList.get() == null ? null : ModList.get().getModFileById(StellarEvolution.MOD_ID);
        } catch (RuntimeException e) {
            return null;
        }
    }

    private record Entry(Identifier id, JsonObject json, String path) {}

    private BuiltInRecipeFiles() {}
}
