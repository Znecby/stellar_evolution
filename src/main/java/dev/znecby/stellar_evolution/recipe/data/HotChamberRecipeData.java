package dev.znecby.stellar_evolution.recipe.data;

import dev.znecby.stellar_evolution.StellarEvolution;
import dev.znecby.stellar_evolution.recipe.RecipeTable;
import dev.znecby.stellar_evolution.thermal.HotChamberRecipe;
import java.util.ArrayList;
import java.util.List;

/**
 * 热室配方的<strong>数据包快照</strong>：服务端给机器用、客户端给 JEI 用，各自持有一份。
 *
 * <p>{@code /reload} 时由 {@link HotChamberRecipeLoader} 构建新快照并原子替换；
 * 单条解析错误只跳过该条，快照照样替换，错误列表留给命令 / 日志查。
 *
 * <p>两段式：重载期只保存 {@link HotChamberRecipeJson}（纯 id / 数值），
 * 首次访问行表时才构造 {@code ItemStack} 与标签。
 */
public final class HotChamberRecipeData {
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

    /** 装配快照：过滤禁用、按 priority + id 排序（此时不解析注册表）。 */
    public static Snapshot build(List<HotChamberRecipeJson> parsed, List<String> errors) {
        List<RecipeDataOrdering.Entry<HotChamberRecipeJson>> entries = new ArrayList<>(parsed.size());
        for (HotChamberRecipeJson json : parsed) {
            entries.add(new RecipeDataOrdering.Entry<>(json.id(), json.priority(), json.disabled(), json));
        }
        List<RecipeDataOrdering.Entry<HotChamberRecipeJson>> sorted = RecipeDataOrdering.activeSorted(entries);
        List<HotChamberRecipeJson> active = new ArrayList<>(sorted.size());
        for (RecipeDataOrdering.Entry<HotChamberRecipeJson> entry : sorted) {
            active.add(entry.value());
        }
        return new Snapshot(List.copyOf(active), List.copyOf(errors),
                sorted.size(), parsed.size() - sorted.size());
    }

    private static void log(String side, Snapshot snapshot) {
        StellarEvolution.LOGGER.info("热室配方数据（{}）：{} 条生效，{} 条禁用，{} 条错误",
                side, snapshot.loaded(), snapshot.skipped(), snapshot.parseErrors().size());
        for (String error : snapshot.parseErrors()) {
            StellarEvolution.LOGGER.error("热室配方数据（{}）：{}", side, error);
        }
    }

    /** 一份快照：排序后的 JSON + 解析错误；行表按需惰性构造。 */
    public static final class Snapshot {
        private final List<HotChamberRecipeJson> recipes;
        private final List<String> parseErrors;
        private final int loaded;
        private final int skipped;

        private volatile RecipeTable<HotChamberRecipe> table;
        private volatile List<String> materializeErrors = List.of();

        private Snapshot(List<HotChamberRecipeJson> recipes, List<String> parseErrors, int loaded, int skipped) {
            this.recipes = recipes;
            this.parseErrors = parseErrors;
            this.loaded = loaded;
            this.skipped = skipped;
        }

        static Snapshot empty() {
            return new Snapshot(List.of(), List.of(), 0, 0);
        }

        /** 全部配方（按 priority）。首次调用会构造物品堆与标签。 */
        public RecipeTable<HotChamberRecipe> table() {
            RecipeTable<HotChamberRecipe> built = table;
            if (built != null) {
                return built;
            }
            synchronized (this) {
                if (table != null) {
                    return table;
                }
                List<HotChamberRecipe> rows = new ArrayList<>(recipes.size());
                List<String> errors = new ArrayList<>();
                for (HotChamberRecipeJson json : recipes) {
                    try {
                        rows.add(json.toRow());
                    } catch (RuntimeException e) {
                        errors.add(json.id() + ": " + e.getMessage());
                    }
                }
                materializeErrors = List.copyOf(errors);
                for (String error : errors) {
                    StellarEvolution.LOGGER.error("热室配方数据：{}", error);
                }
                table = new RecipeTable<>(rows);
                return table;
            }
        }

        /** 全部配方（按 priority）。 */
        public List<HotChamberRecipe> all() {
            return table().entries();
        }

        /** 解析错误 + 构造配方时的错误（访问会触发一次惰性构造）。 */
        public List<String> errors() {
            table();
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
    }

    private HotChamberRecipeData() {}
}
