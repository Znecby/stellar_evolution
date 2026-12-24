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
 * 工艺机配方加载器：扫描 {@code data/<ns>/recipe_data/process/*.json}。
 * <p>与材料机加载器同口径：单条解析失败只跳过该条并记错误；没有文件时为空快照（合法）。
 */
public final class ProcessRecipeLoader extends SimplePreparableReloadListener<ProcessRecipeData.Snapshot> {
    public static final String DIRECTORY = "recipe_data/process";

    private static final FileToIdConverter FILES = FileToIdConverter.json(DIRECTORY);

    private final Consumer<ProcessRecipeData.Snapshot> sink;

    public ProcessRecipeLoader(Consumer<ProcessRecipeData.Snapshot> sink) {
        this.sink = sink;
    }

    @Override
    protected ProcessRecipeData.Snapshot prepare(ResourceManager manager, ProfilerFiller profiler) {
        List<ProcessRecipeJson> parsed = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        Map<Identifier, Resource> resources = FILES.listMatchingResources(manager);
        for (Map.Entry<Identifier, Resource> entry : resources.entrySet()) {
            Identifier id = FILES.fileToId(entry.getKey());
            try (Reader reader = entry.getValue().openAsReader()) {
                JsonElement root = JsonParser.parseReader(reader);
                if (!root.isJsonObject()) {
                    throw new RecipeJsonException("根节点必须是 JSON 对象");
                }
                parsed.add(ProcessRecipeJson.parse(id, root.getAsJsonObject()));
            } catch (RecipeJsonException e) {
                errors.add(id + ": " + e.getMessage());
            } catch (Exception e) {
                errors.add(id + ": " + e.getClass().getSimpleName() + ": " + e.getMessage());
            }
        }
        if (parsed.isEmpty() && errors.isEmpty()) {
            parsed.addAll(BuiltInRecipeFiles.parse(DIRECTORY, ProcessRecipeJson::parse, errors));
        }
        parsed.removeIf(json -> !RecipeModCondition.isSatisfied(json.neededMod()));
        return ProcessRecipeData.build(parsed, errors);
    }

    @Override
    protected void apply(ProcessRecipeData.Snapshot snapshot, ResourceManager manager, ProfilerFiller profiler) {
        sink.accept(snapshot);
    }

    @Override
    public String getName() {
        return "stellar_evolution:process_recipes";
    }
}
