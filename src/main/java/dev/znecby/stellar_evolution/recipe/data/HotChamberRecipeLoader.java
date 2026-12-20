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
 * 热室配方 JSON 的加载器：扫描 {@code data/<ns>/recipe_data/hot_chamber/*.json}，
 * 解析成 {@link HotChamberRecipeData.Snapshot}。
 *
 * <p>服务端与客户端各注册一个实例；单条解析失败只跳过该条并记录错误。
 * 文件名（去掉 {@code .json}）就是配方 id。
 */
public final class HotChamberRecipeLoader extends SimplePreparableReloadListener<HotChamberRecipeData.Snapshot> {
    public static final String DIRECTORY = "recipe_data/hot_chamber";

    private static final FileToIdConverter FILES = FileToIdConverter.json(DIRECTORY);

    private final Consumer<HotChamberRecipeData.Snapshot> sink;

    public HotChamberRecipeLoader(Consumer<HotChamberRecipeData.Snapshot> sink) {
        this.sink = sink;
    }

    @Override
    protected HotChamberRecipeData.Snapshot prepare(ResourceManager manager, ProfilerFiller profiler) {
        List<HotChamberRecipeJson> parsed = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        Map<Identifier, Resource> resources = FILES.listMatchingResources(manager);
        for (Map.Entry<Identifier, Resource> entry : resources.entrySet()) {
            Identifier id = FILES.fileToId(entry.getKey());
            try (Reader reader = entry.getValue().openAsReader()) {
                JsonElement root = JsonParser.parseReader(reader);
                if (!root.isJsonObject()) {
                    throw new RecipeJsonException("根节点必须是 JSON 对象");
                }
                parsed.add(HotChamberRecipeJson.parse(id, root.getAsJsonObject()));
            } catch (RecipeJsonException e) {
                errors.add(id + ": " + e.getMessage());
            } catch (Exception e) {
                errors.add(id + ": " + e.getClass().getSimpleName() + ": " + e.getMessage());
            }
        }
        if (parsed.isEmpty() && errors.isEmpty()) {
            parsed.addAll(BuiltInRecipeFiles.parse(DIRECTORY, HotChamberRecipeJson::parse, errors));
        }
        // needed_mod 条件：对应模组未加载时静默跳过（不计错误，不进快照 / JEI）
        parsed.removeIf(json -> !RecipeModCondition.isSatisfied(json.neededMod()));
        return HotChamberRecipeData.build(parsed, errors);
    }

    @Override
    protected void apply(HotChamberRecipeData.Snapshot snapshot, ResourceManager manager, ProfilerFiller profiler) {
        sink.accept(snapshot);
    }

    @Override
    public String getName() {
        return "stellar_evolution:hot_chamber_recipes";
    }
}
