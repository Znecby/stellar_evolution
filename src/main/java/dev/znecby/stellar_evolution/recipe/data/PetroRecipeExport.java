package dev.znecby.stellar_evolution.recipe.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.znecby.stellar_evolution.StellarEvolution;
import dev.znecby.stellar_evolution.petro.PetroLine;
import dev.znecby.stellar_evolution.petro.PetroMachineKind;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 临时导出工具：把<strong>现有代码内置的石化表</strong>按原表序导出成数据包 JSON（P5 删除）。
 *
 * <p>触发方式：服务端 JVM 带 {@code -Dstellar_evolution.exportRecipes=<目录>}（Gradle 用
 * {@code -PexportRecipes=<目录>} 透传）。必须等 <strong>服务器启动完成</strong>再导出 ——
 * 数据包重载阶段物品 / 流体的数据组件还没绑定，提前读 {@link PetroLine} 会初始化失败。
 *
 * <p>导出顺序 = {@link PetroLine} 的表序；每台机器从 {@code priority = 0} 起递增，
 * 保证切到 JSON 后「表序 = 优先级」与代码表完全一致。
 */
@EventBusSubscriber(modid = StellarEvolution.MOD_ID)
public final class PetroRecipeExport {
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
        Path root = Path.of(directory, "petro");
        try {
            Files.createDirectories(root);
            int count = 0;
            for (PetroMachineKind kind : PetroMachineKind.values()) {
                int priority = 0;
                for (PetroLine.Row row : PetroLine.rows(kind)) {
                    PetroRecipeJson json = PetroRecipeJson.fromRow(priority++, row);
                    Path file = root.resolve(row.id() + ".json");
                    Files.writeString(file, GSON.toJson(json.toJson()) + "\n", StandardCharsets.UTF_8);
                    count++;
                }
            }
            StellarEvolution.LOGGER.info("石化配方已导出 {} 条到 {}", count, root.toAbsolutePath());
        } catch (IOException e) {
            StellarEvolution.LOGGER.error("石化配方导出失败：{}", root.toAbsolutePath(), e);
        }
    }

    private PetroRecipeExport() {}
}
