package dev.znecby.stellar_evolution.recipe.data;

import dev.znecby.stellar_evolution.StellarEvolution;
import dev.znecby.stellar_evolution.chip.ChipMachineKind;
import dev.znecby.stellar_evolution.chip.ProcessRecipe;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * 芯片工艺机配方的数据包快照：服务端结算与客户端 JEI / 预览共用。
 * <p>本轮无内置配方条目，空快照即可正常运行；后续只需往
 * {@code data/stellar_evolution/recipe_data/process/} 放 JSON 即可被机器读到。
 */
public final class ProcessRecipeData {
    private static volatile Snapshot server = Snapshot.empty();
    private static volatile Snapshot client = Snapshot.empty();

    public static Snapshot server() {
        return server;
    }

    public static Snapshot client() {
        return client;
    }

    public static void applyServer(Snapshot snapshot) {
        server = snapshot;
        log("服务端", snapshot);
    }

    public static void applyClient(Snapshot snapshot) {
        client = snapshot;
        log("客户端", snapshot);
    }

    public static Snapshot build(List<ProcessRecipeJson> parsed, List<String> errors) {
        List<RecipeDataOrdering.Entry<ProcessRecipeJson>> entries = new ArrayList<>(parsed.size());
        for (ProcessRecipeJson json : parsed) {
            entries.add(new RecipeDataOrdering.Entry<>(json.id(), json.priority(), json.disabled(), json));
        }
        List<RecipeDataOrdering.Entry<ProcessRecipeJson>> sorted = RecipeDataOrdering.activeSorted(entries);
        Map<ChipMachineKind, List<ProcessRecipeJson>> grouped = new EnumMap<>(ChipMachineKind.class);
        for (RecipeDataOrdering.Entry<ProcessRecipeJson> entry : sorted) {
            ProcessRecipeJson json = entry.value();
            grouped.computeIfAbsent(json.kind(), kind -> new ArrayList<>()).add(json);
        }
        return new Snapshot(Map.copyOf(grouped), List.copyOf(errors),
                sorted.size(), parsed.size() - sorted.size());
    }

    private static void log(String side, Snapshot snapshot) {
        StellarEvolution.LOGGER.info("工艺机配方数据（{}）：{} 条生效，{} 条禁用，{} 条错误",
                side, snapshot.loaded(), snapshot.skipped(), snapshot.parseErrors().size());
        for (String error : snapshot.parseErrors()) {
            StellarEvolution.LOGGER.error("工艺机配方数据（{}）：{}", side, error);
        }
    }

    public static final class Snapshot {
        private final Map<ChipMachineKind, List<ProcessRecipeJson>> recipes;
        private final List<String> parseErrors;
        private final int loaded;
        private final int skipped;

        private volatile Map<ChipMachineKind, List<ProcessRecipe>> rows;
        private volatile List<String> materializeErrors = List.of();

        private Snapshot(Map<ChipMachineKind, List<ProcessRecipeJson>> recipes,
                         List<String> parseErrors, int loaded, int skipped) {
            this.recipes = recipes;
            this.parseErrors = parseErrors;
            this.loaded = loaded;
            this.skipped = skipped;
        }

        static Snapshot empty() {
            return new Snapshot(Map.of(), List.of(), 0, 0);
        }

        /** 某机种的配方列表（已按 priority + id 排序）。首次访问时物化。 */
        public List<ProcessRecipe> recipes(ChipMachineKind kind) {
            return rows().getOrDefault(kind, List.of());
        }

        public List<String> errors() {
            rows();
            List<String> all = new ArrayList<>(parseErrors);
            all.addAll(materializeErrors);
            return List.copyOf(all);
        }

        public List<String> parseErrors() {
            return parseErrors;
        }

        public int loaded() {
            return loaded;
        }

        public int skipped() {
            return skipped;
        }

        private Map<ChipMachineKind, List<ProcessRecipe>> rows() {
            Map<ChipMachineKind, List<ProcessRecipe>> built = rows;
            if (built != null) {
                return built;
            }
            synchronized (this) {
                if (rows != null) {
                    return rows;
                }
                Map<ChipMachineKind, List<ProcessRecipe>> result = new EnumMap<>(ChipMachineKind.class);
                List<String> errors = new ArrayList<>();
                for (Map.Entry<ChipMachineKind, List<ProcessRecipeJson>> entry : recipes.entrySet()) {
                    List<ProcessRecipe> list = new ArrayList<>(entry.getValue().size());
                    for (ProcessRecipeJson json : entry.getValue()) {
                        try {
                            list.add(json.toRow());
                        } catch (RuntimeException e) {
                            errors.add(json.id() + ": " + e.getMessage());
                        }
                    }
                    result.put(entry.getKey(), List.copyOf(list));
                }
                materializeErrors = List.copyOf(errors);
                for (String error : errors) {
                    StellarEvolution.LOGGER.error("工艺机配方数据：{}", error);
                }
                rows = Map.copyOf(result);
                return rows;
            }
        }
    }

    private ProcessRecipeData() {}
}
