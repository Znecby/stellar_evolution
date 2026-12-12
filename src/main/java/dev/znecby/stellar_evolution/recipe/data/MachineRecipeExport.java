package dev.znecby.stellar_evolution.recipe.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.znecby.stellar_evolution.StellarEvolution;
import dev.znecby.stellar_evolution.machine.MachineKind;
import dev.znecby.stellar_evolution.machine.MachineRecipe;
import dev.znecby.stellar_evolution.machine.MachineRecipes;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 临时导出工具：把<strong>现有代码内置的材料机表</strong>按原表序导出成数据包 JSON（P5 删除）。
 *
 * <p>触发方式：服务端 JVM 带 {@code -Dstellar_evolution.exportRecipes=<目录>}。
 * 必须等 <strong>服务器启动完成</strong>再导出。
 *
 * <p>配方本身没有 id，导出时用「机种 + 输入（标签行用 tag）+ 模具」作文件名，重名再加序号。
 */
@EventBusSubscriber(modid = StellarEvolution.MOD_ID)
public final class MachineRecipeExport {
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
        Path root = Path.of(directory, "machine");
        try {
            Files.createDirectories(root);
            Map<String, Integer> used = new HashMap<>();
            int count = 0;
            for (MachineKind kind : MachineKind.values()) {
                int priority = 0;
                for (MachineRecipe row : MachineRecipes.samplesFor(kind)) {
                    String base = MachineRecipeJson.exportPath(kind, row);
                    int seen = used.merge(base, 1, Integer::sum);
                    String unique = seen == 1 ? base : base + "_" + seen;
                    MachineRecipeJson json = MachineRecipeJson.fromRow(
                            Identifier.fromNamespaceAndPath(StellarEvolution.MOD_ID, unique),
                            priority++, kind, row);
                    Files.writeString(root.resolve(unique + ".json"), GSON.toJson(json.toJson()) + "\n",
                            StandardCharsets.UTF_8);
                    count++;
                }
            }
            StellarEvolution.LOGGER.info("材料机配方已导出 {} 条到 {}", count, root.toAbsolutePath());
        } catch (IOException | RuntimeException e) {
            StellarEvolution.LOGGER.error("材料机配方导出失败：{}", root.toAbsolutePath(), e);
        }
    }

    private MachineRecipeExport() {}
}
