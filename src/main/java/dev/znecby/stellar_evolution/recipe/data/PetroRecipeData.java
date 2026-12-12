package dev.znecby.stellar_evolution.recipe.data;

import dev.znecby.stellar_evolution.StellarEvolution;
import dev.znecby.stellar_evolution.petro.PetroLine;
import dev.znecby.stellar_evolution.petro.PetroMachineKind;
import dev.znecby.stellar_evolution.recipe.RecipeTable;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * 石化配方的<strong>数据包快照</strong>：服务端给机器用、客户端给 JEI 用，各自持有一份。
 *
 * <p>{@code /reload} 时由 {@link PetroRecipeLoader} 构建新快照并原子替换；
 * 单条解析错误只跳过该条，快照照样替换，错误列表留给命令 / 日志查。
 *
 * <p><strong>两段式</strong>：重载期只保存 {@link PetroRecipeJson}（纯 id / 数值），
 * 首次访问行表时才解析物品 / 流体注册表 —— 数据包重载阶段 Holder 组件尚未绑定，
 * 提前构造 {@code FluidResource} 会崩（见 {@link PetroRecipeJson} 注释）。
 */
public final class PetroRecipeData {
    private static final RecipeTable<PetroLine.Row> EMPTY = new RecipeTable<>(List.of());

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
    public static Snapshot build(List<PetroRecipeJson> parsed, List<String> errors) {
        List<RecipeDataOrdering.Entry<PetroRecipeJson>> entries = new ArrayList<>(parsed.size());
        for (PetroRecipeJson json : parsed) {
            entries.add(new RecipeDataOrdering.Entry<>(json.id(), json.priority(), json.disabled(), json));
        }
        List<RecipeDataOrdering.Entry<PetroRecipeJson>> sorted = RecipeDataOrdering.activeSorted(entries);

        Map<PetroMachineKind, List<PetroRecipeJson>> grouped = new EnumMap<>(PetroMachineKind.class);
        for (RecipeDataOrdering.Entry<PetroRecipeJson> entry : sorted) {
            PetroRecipeJson json = entry.value();
            grouped.computeIfAbsent(json.machine(), kind -> new ArrayList<>()).add(json);
        }
        return new Snapshot(Map.copyOf(grouped), List.copyOf(errors),
                sorted.size(), parsed.size() - sorted.size());
    }

    private static void log(String side, Snapshot snapshot) {
        StellarEvolution.LOGGER.info("石化配方数据（{}）：{} 条生效，{} 条禁用，{} 条错误",
                side, snapshot.loaded(), snapshot.skipped(), snapshot.parseErrors().size());
        for (String error : snapshot.parseErrors()) {
            StellarEvolution.LOGGER.error("石化配方数据（{}）：{}", side, error);
        }
    }

    /** 一份快照：按机种分组的 JSON + 解析错误；行表按需惰性构造。 */
    public static final class Snapshot {
        private final Map<PetroMachineKind, List<PetroRecipeJson>> recipes;
        private final List<String> parseErrors;
        private final int loaded;
        private final int skipped;

        private volatile Map<PetroMachineKind, RecipeTable<PetroLine.Row>> tables;
        private volatile List<String> materializeErrors = List.of();

        private Snapshot(Map<PetroMachineKind, List<PetroRecipeJson>> recipes,
                         List<String> parseErrors, int loaded, int skipped) {
            this.recipes = recipes;
            this.parseErrors = parseErrors;
            this.loaded = loaded;
            this.skipped = skipped;
        }

        static Snapshot empty() {
            return new Snapshot(Map.of(), List.of(), 0, 0);
        }

        /** 某机种的行表（没有就是空表）。首次调用会解析注册表并构造行。 */
        public RecipeTable<PetroLine.Row> table(PetroMachineKind kind) {
            return tables().getOrDefault(kind, EMPTY);
        }

        /** 全部行（按机种枚举顺序，机内按 priority）。 */
        public List<PetroLine.Row> all() {
            List<PetroLine.Row> list = new ArrayList<>();
            for (PetroMachineKind kind : PetroMachineKind.values()) {
                list.addAll(table(kind).entries());
            }
            return List.copyOf(list);
        }

        /** 解析错误 + 构造行时的错误（访问会触发一次惰性构造）。 */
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

        private Map<PetroMachineKind, RecipeTable<PetroLine.Row>> tables() {
            Map<PetroMachineKind, RecipeTable<PetroLine.Row>> built = tables;
            if (built != null) {
                return built;
            }
            synchronized (this) {
                if (tables != null) {
                    return tables;
                }
                Map<PetroMachineKind, RecipeTable<PetroLine.Row>> result = new EnumMap<>(PetroMachineKind.class);
                List<String> errors = new ArrayList<>();
                for (Map.Entry<PetroMachineKind, List<PetroRecipeJson>> entry : recipes.entrySet()) {
                    List<PetroLine.Row> rows = new ArrayList<>(entry.getValue().size());
                    for (PetroRecipeJson json : entry.getValue()) {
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
                    StellarEvolution.LOGGER.error("石化配方数据：{}", error);
                }
                tables = Map.copyOf(result);
                return tables;
            }
        }
    }

    private PetroRecipeData() {}
}
