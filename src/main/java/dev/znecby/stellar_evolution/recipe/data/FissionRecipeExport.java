package dev.znecby.stellar_evolution.recipe.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.znecby.stellar_evolution.StellarEvolution;
import dev.znecby.stellar_evolution.fission.FissionMachineKind;
import dev.znecby.stellar_evolution.fission.FissionRecipe;
import dev.znecby.stellar_evolution.fission.FissionRecipes;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.Map;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 临时导出工具：把<strong>现有代码内置的裂变表</strong>按原表序导出成数据包 JSON（P5 删除）。
 *
 * <p>触发方式：服务端 JVM 带 {@code -Dstellar_evolution.exportRecipes=<目录>}（Gradle 用
 * {@code -PexportRecipes=<目录>} 透传）。必须等 <strong>服务器启动完成</strong>再导出 ——
 * 数据包重载阶段物品 / 流体的数据组件还没绑定，提前读配方表会初始化失败。
 *
 * <p>每台机器从 {@code priority = 0} 起递增，保证切到 JSON 后「表序 = 优先级」与代码表一致。
 */
@EventBusSubscriber(modid = StellarEvolution.MOD_ID)
public final class FissionRecipeExport {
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
        Path root = Path.of(directory, "fission");
        try {
            Files.createDirectories(root);
            Map<FissionMachineKind, Integer> priorities = new EnumMap<>(FissionMachineKind.class);
            int count = 0;
            for (FissionRecipe recipe : FissionRecipes.all()) {
                int priority = priorities.merge(recipe.kind(), 1, Integer::sum) - 1;
                FissionRecipeJson json = FissionRecipeJson.fromRow(priority, recipe);
                Path file = root.resolve(recipe.id() + ".json");
                Files.writeString(file, GSON.toJson(json.toJson()) + "\n", StandardCharsets.UTF_8);
                count++;
            }
            StellarEvolution.LOGGER.info("裂变配方已导出 {} 条到 {}", count, root.toAbsolutePath());
        } catch (IOException | RuntimeException e) {
            StellarEvolution.LOGGER.error("裂变配方导出失败：{}", root.toAbsolutePath(), e);
        }
    }

    private FissionRecipeExport() {}
}
