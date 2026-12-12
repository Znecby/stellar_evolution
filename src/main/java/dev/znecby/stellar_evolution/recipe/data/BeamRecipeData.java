package dev.znecby.stellar_evolution.recipe.data;

import dev.znecby.stellar_evolution.StellarEvolution;
import dev.znecby.stellar_evolution.fission.FissionMachineKind;
import dev.znecby.stellar_evolution.particle.BeamRecipes;
import dev.znecby.stellar_evolution.recipe.RecipeTable;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * 束流配方的<strong>数据包快照</strong>：服务端给机器用、客户端给 JEI 用，各自持有一份。
 *
 * <p>{@code /reload} 时由 {@link BeamRecipeLoader} 构建新快照并原子替换；
 * 单条解析错误只跳过该条，快照照样替换，错误列表留给命令 / 日志查。
 *
 * <p>与其它家族同一套两段式：重载期只保存 {@link BeamRecipeJson}（纯 id / 数值），
 * 首次访问行表时才解析物品 / 流体注册表（详见 {@link BeamRecipeJson}）。
 */
public final class BeamRecipeData {
    private static final RecipeTable<BeamRecipes.Recipe> EMPTY = new RecipeTable<>(List.of());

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

    /** 装配快照：过滤禁用、按 priority + id 排序、按机器分组（此时不解析注册表）。 */
    public static Snapshot build(List<BeamRecipeJson> parsed, List<String> errors) {
        List<RecipeDataOrdering.Entry<BeamRecipeJson>> entries = new ArrayList<>(parsed.size());
        for (BeamRecipeJson json : parsed) {
            entries.add(new RecipeDataOrdering.Entry<>(json.id(), json.priority(), json.disabled(), json));
        }
        List<RecipeDataOrdering.Entry<BeamRecipeJson>> sorted = RecipeDataOrdering.activeSorted(entries);

        Map<FissionMachineKind, List<BeamRecipeJson>> grouped = new EnumMap<>(FissionMachineKind.class);
        for (RecipeDataOrdering.Entry<BeamRecipeJson> entry : sorted) {
            BeamRecipeJson json = entry.value();
            grouped.computeIfAbsent(json.machine(), machine -> new ArrayList<>()).add(json);
        }
        return new Snapshot(Map.copyOf(grouped), List.copyOf(errors),
                sorted.size(), parsed.size() - sorted.size());
    }

    private static void log(String side, Snapshot snapshot) {
        StellarEvolution.LOGGER.info("束流配方数据（{}）：{} 条生效，{} 条禁用，{} 条错误",
                side, snapshot.loaded(), snapshot.skipped(), snapshot.parseErrors().size());
        for (String error : snapshot.parseErrors()) {
            StellarEvolution.LOGGER.error("束流配方数据（{}）：{}", side, error);
        }
    }

    /** 一份快照：按机器分组的 JSON + 解析错误；行表按需惰性构造。 */
    public static final class Snapshot {
        private final Map<FissionMachineKind, List<BeamRecipeJson>> recipes;
        private final List<String> parseErrors;
        private final int loaded;
        private final int skipped;

        private volatile Map<FissionMachineKind, RecipeTable<BeamRecipes.Recipe>> tables;
        private volatile List<String> materializeErrors = List.of();

        private Snapshot(Map<FissionMachineKind, List<BeamRecipeJson>> recipes,
                         List<String> parseErrors, int loaded, int skipped) {
            this.recipes = recipes;
            this.parseErrors = parseErrors;
            this.loaded = loaded;
            this.skipped = skipped;
        }

        static Snapshot empty() {
            return new Snapshot(Map.of(), List.of(), 0, 0);
        }

        /** 某台机器的行表（没有就是空表）。首次调用会解析注册表并构造配方。 */
        public RecipeTable<BeamRecipes.Recipe> table(FissionMachineKind machine) {
            return tables().getOrDefault(machine, EMPTY);
        }

        /** 全部配方（按机器枚举顺序，机内按 priority）。 */
        public List<BeamRecipes.Recipe> all() {
            List<BeamRecipes.Recipe> list = new ArrayList<>();
            for (FissionMachineKind machine : FissionMachineKind.values()) {
                list.addAll(table(machine).entries());
            }
            return List.copyOf(list);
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

        private Map<FissionMachineKind, RecipeTable<BeamRecipes.Recipe>> tables() {
            Map<FissionMachineKind, RecipeTable<BeamRecipes.Recipe>> built = tables;
            if (built != null) {
                return built;
            }
            synchronized (this) {
                if (tables != null) {
                    return tables;
                }
                Map<FissionMachineKind, RecipeTable<BeamRecipes.Recipe>> result =
                        new EnumMap<>(FissionMachineKind.class);
                List<String> errors = new ArrayList<>();
                for (Map.Entry<FissionMachineKind, List<BeamRecipeJson>> entry : recipes.entrySet()) {
                    List<BeamRecipes.Recipe> rows = new ArrayList<>(entry.getValue().size());
                    for (BeamRecipeJson json : entry.getValue()) {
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
                    StellarEvolution.LOGGER.error("束流配方数据：{}", error);
                }
                tables = Map.copyOf(result);
                return tables;
            }
        }
    }

    private BeamRecipeData() {}
}
