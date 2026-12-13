package dev.znecby.stellar_evolution.recipe.data;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

/**
 * 回旋加速器配方 JSON 的加载器：扫描 {@code data/<ns>/recipe_data/cyclotron/*.json}，
 * 解析成 {@link CyclotronRecipeData.Snapshot}。
 *
 * <p>服务端与客户端各注册一个实例；单条解析失败只跳过该条并记录错误。
 * 文件名（去掉 {@code .json}）就是配方 id。
 */
public final class CyclotronRecipeLoader extends SimplePreparableReloadListener<CyclotronRecipeData.Snapshot> {
    public static final String DIRECTORY = "recipe_data/cyclotron";

    private static final FileToIdConverter FILES = FileToIdConverter.json(DIRECTORY);

    private final Consumer<CyclotronRecipeData.Snapshot> sink;

    public CyclotronRecipeLoader(Consumer<CyclotronRecipeData.Snapshot> sink) {
        this.sink = sink;
    }

    @Override
    protected CyclotronRecipeData.Snapshot prepare(ResourceManager manager, ProfilerFiller profiler) {
        List<CyclotronRecipeJson> parsed = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        Map<Identifier, Resource> resources = FILES.listMatchingResources(manager);
        for (Map.Entry<Identifier, Resource> entry : resources.entrySet()) {
            Identifier id = FILES.fileToId(entry.getKey());
            try (Reader reader = entry.getValue().openAsReader()) {
                JsonElement root = JsonParser.parseReader(reader);
                if (!root.isJsonObject()) {
                    throw new RecipeJsonException("根节点必须是 JSON 对象");
                }
                parsed.add(CyclotronRecipeJson.parse(id, root.getAsJsonObject()));
            } catch (RecipeJsonException e) {
                errors.add(id + ": " + e.getMessage());
            } catch (Exception e) {
                errors.add(id + ": " + e.getClass().getSimpleName() + ": " + e.getMessage());
            }
        }
        if (parsed.isEmpty() && errors.isEmpty()) {
            parsed.addAll(BuiltInRecipeFiles.parse(DIRECTORY, CyclotronRecipeJson::parse, errors));
        }
        return CyclotronRecipeData.build(parsed, errors);
    }

    @Override
    protected void apply(CyclotronRecipeData.Snapshot snapshot, ResourceManager manager, ProfilerFiller profiler) {
        sink.accept(snapshot);
    }

    @Override
    public String getName() {
        return "stellar_evolution:cyclotron_recipes";
    }
}
