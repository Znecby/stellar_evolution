package dev.znecby.stellar_evolution.recipe.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.znecby.stellar_evolution.StellarEvolution;
import dev.znecby.stellar_evolution.welding.WeldingRecipes;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 临时导出工具：把<strong>现有代码内置的焊接表</strong>按原表序导出成数据包 JSON（P5 删除）。
 *
 * <p>触发方式：服务端 JVM 带 {@code -Dstellar_evolution.exportRecipes=<目录>}。
 * 必须等 <strong>服务器启动完成</strong>再导出。
 */
@EventBusSubscriber(modid = StellarEvolution.MOD_ID)
public final class WeldingRecipeExport {
    private static final String PROPERTY = "stellar_evolution.exportRecipes";
    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .disableHtmlEscaping()
            .create();

    private static boolean exported;

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        maybeExport();
    }

    static void maybeExport() {
        String directory = System.getProperty(PROPERTY);
        if (directory == null || directory.isBlank() || exported) {
            return;
        }
        exported = true;
        Path root = Path.of(directory, "welding");
        try {
            Files.createDirectories(root);
            int priority = 0;
            int count = 0;
            for (WeldingRecipes.Recipe recipe : WeldingRecipes.all()) {
                WeldingRecipeJson json = WeldingRecipeJson.fromRow(priority++, recipe);
                Path file = root.resolve(json.id().getPath() + ".json");
                Files.writeString(file, GSON.toJson(json.toJson()) + "\n", StandardCharsets.UTF_8);
                count++;
            }
            StellarEvolution.LOGGER.info("焊接配方已导出 {} 条到 {}", count, root.toAbsolutePath());
        } catch (IOException | RuntimeException e) {
            StellarEvolution.LOGGER.error("焊接配方导出失败：{}", root.toAbsolutePath(), e);
        }
    }

    private WeldingRecipeExport() {}
}
