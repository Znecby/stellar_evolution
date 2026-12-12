package dev.znecby.stellar_evolution.recipe.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.znecby.stellar_evolution.StellarEvolution;
import dev.znecby.stellar_evolution.bio.BioRecipe;
import dev.znecby.stellar_evolution.bio.BioRecipeType;
import dev.znecby.stellar_evolution.bio.BioRecipes;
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
 * 临时导出工具：把<strong>现有代码内置的生化表</strong>按原表序导出成数据包 JSON（P5 删除）。
 *
 * <p>触发方式：服务端 JVM 带 {@code -Dstellar_evolution.exportRecipes=<目录>}（Gradle 用
 * {@code -PexportRecipes=<目录>} 透传）。必须等 <strong>服务器启动完成</strong>再导出 ——
 * 数据包重载阶段物品 / 流体的数据组件还没绑定，提前读配方表会初始化失败。
 *
 * <p>导出顺序 = 内置表的表序；每类配方从 {@code priority = 0} 起递增，
 * 保证切到 JSON 后「表序 = 优先级」与代码表完全一致。
 */
@EventBusSubscriber(modid = StellarEvolution.MOD_ID)
public final class BioRecipeExport {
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
        Path root = Path.of(directory, "bio");
        try {
            Files.createDirectories(root);
            Map<BioRecipeType, Integer> priorities = new EnumMap<>(BioRecipeType.class);
            int count = 0;
            for (BioRecipe recipe : BioRecipes.all()) {
                int priority = priorities.merge(recipe.type(), 1, Integer::sum) - 1;
                BioRecipeJson json = BioRecipeJson.fromRow(priority, recipe);
                Path file = root.resolve(recipe.id() + ".json");
                Files.writeString(file, GSON.toJson(json.toJson()) + "\n", StandardCharsets.UTF_8);
                count++;
            }
            StellarEvolution.LOGGER.info("生化配方已导出 {} 条到 {}", count, root.toAbsolutePath());
        } catch (IOException | RuntimeException e) {
            StellarEvolution.LOGGER.error("生化配方导出失败：{}", root.toAbsolutePath(), e);
        }
    }

    private BioRecipeExport() {}
}
