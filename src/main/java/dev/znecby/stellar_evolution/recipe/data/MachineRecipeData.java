package dev.znecby.stellar_evolution.recipe.data;

import dev.znecby.stellar_evolution.StellarEvolution;
import dev.znecby.stellar_evolution.machine.MachineKind;
import dev.znecby.stellar_evolution.machine.MachineRecipe;
import dev.znecby.stellar_evolution.recipe.RecipeTable;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * 材料加工机械配方的<strong>数据包快照</strong>：服务端给机器用、客户端给 JEI 用，各自持有一份。
 *
 * <p>{@code /reload} 时由 {@link MachineRecipeLoader} 构建新快照并原子替换；
 * 单条解析错误只跳过该条，快照照样替换，错误列表留给命令 / 日志查。
 *
 * <p>两段式：重载期只保存 {@link MachineRecipeJson}（纯 id / 数值），
 * 首次访问行表时才构造 {@code ItemStack} 与标签。
 */
public final class MachineRecipeData {
    private static final RecipeTable<MachineRecipe> EMPTY = new RecipeTable<>(List.of());

    private static volatile Snapshot server = Snapshot.empty();
    private static volatile Snapshot client = Snapshot.empty();

    /** 服务端快照（机器结算用）。 */
    public static Snapshot server() {
        return server;
    }

    /** 客户端快照（JEI 用；与客户端资源包一致）。 */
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

    /** 装配快照：过滤禁用、按 priority + id 排序、按机种分组（此时不解析注册表）。 */
    public static Snapshot build(List<MachineRecipeJson> parsed, List<String> errors) {
        List<RecipeDataOrdering.Entry<MachineRecipeJson>> entries = new ArrayList<>(parsed.size());
        for (MachineRecipeJson json : parsed) {
            entries.add(new RecipeDataOrdering.Entry<>(json.id(), json.priority(), json.disabled(), json));
        }
        List<RecipeDataOrdering.Entry<MachineRecipeJson>> sorted = RecipeDataOrdering.activeSorted(entries);

        Map<MachineKind, List<MachineRecipeJson>> grouped = new EnumMap<>(MachineKind.class);
        for (RecipeDataOrdering.Entry<MachineRecipeJson> entry : sorted) {
            MachineRecipeJson json = entry.value();
            grouped.computeIfAbsent(json.kind(), kind -> new ArrayList<>()).add(json);
        }
        return new Snapshot(Map.copyOf(grouped), List.copyOf(errors),
                sorted.size(), parsed.size() - sorted.size());
    }

    private static void log(String side, Snapshot snapshot) {
        StellarEvolution.LOGGER.info("材料机配方数据（{}）：{} 条生效，{} 条禁用，{} 条错误",
                side, snapshot.loaded(), snapshot.skipped(), snapshot.parseErrors().size());
        for (String error : snapshot.parseErrors()) {
            StellarEvolution.LOGGER.error("材料机配方数据（{}）：{}", side, error);
        }
    }

    /** 一份快照：按机种分组的 JSON + 解析错误；行表按需惰性构造。 */
    public static final class Snapshot {
        private final Map<MachineKind, List<MachineRecipeJson>> recipes;
        private final List<String> parseErrors;
        private final int loaded;
        private final int skipped;

        private volatile Map<MachineKind, RecipeTable<MachineRecipe>> tables;
        private volatile List<String> materializeErrors = List.of();

        private Snapshot(Map<MachineKind, List<MachineRecipeJson>> recipes,
                         List<String> parseErrors, int loaded, int skipped) {
            this.recipes = recipes;
            this.parseErrors = parseErrors;
            this.loaded = loaded;
            this.skipped = skipped;
        }

        static Snapshot empty() {
            return new Snapshot(Map.of(), List.of(), 0, 0);
        }

        /** 某机种的行表（没有就是空表）。首次调用会构造物品堆与标签。 */
        public RecipeTable<MachineRecipe> table(MachineKind kind) {
            return tables().getOrDefault(kind, EMPTY);
        }

        public List<MachineRecipe> rows(MachineKind kind) {
            return table(kind).entries();
        }

        /** 解析错误 + 构造配方时的错误（访问会触发一次惰性构造）。 */
        public List<String> errors() {
            tables();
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

        private Map<MachineKind, RecipeTable<MachineRecipe>> tables() {
            Map<MachineKind, RecipeTable<MachineRecipe>> built = tables;
            if (built != null) {
                return built;
            }
            synchronized (this) {
                if (tables != null) {
                    return tables;
                }
                Map<MachineKind, RecipeTable<MachineRecipe>> result = new EnumMap<>(MachineKind.class);
                List<String> errors = new ArrayList<>();
                for (Map.Entry<MachineKind, List<MachineRecipeJson>> entry : recipes.entrySet()) {
                    List<MachineRecipe> rows = new ArrayList<>(entry.getValue().size());
                    for (MachineRecipeJson json : entry.getValue()) {
                        try {
                            rows.add(json.toRow());
                        } catch (RuntimeException e) {
                            errors.add(json.id() + ": " + e.getMessage());
                        }
                    }
                    result.put(entry.getKey(), new RecipeTable<>(rows));
                }
                materializeErrors = List.copyOf(errors);
                for (String error : errors) {
                    StellarEvolution.LOGGER.error("材料机配方数据：{}", error);
                }
                tables = Map.copyOf(result);
                return tables;
            }
        }
    }

    private MachineRecipeData() {}
}
