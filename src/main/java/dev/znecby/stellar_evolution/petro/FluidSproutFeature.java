package dev.znecby.stellar_evolution.petro;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.BulkSectionAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.material.Fluids;
import org.apache.commons.lang3.mutable.MutableInt;

/**
 * 地下流体泉：在地表以下灌出一个流体球，并按概率向上打出一根喷泉柱。
 *
 * <p>本类为独立实现：先按球体范围逐格填充，再决定是否从原点向上喷发。
 * 球体不筛选目标方块（直接覆盖），原点必须位于地表以下；喷发柱会一直升到
 * 「地表 + 随机偏移」，地表以下的部分额外向四邻扩展，形成地表的十字形泉眼。
 */
public class FluidSproutFeature extends Feature<FluidSproutConfiguration> {
    public FluidSproutFeature() {
        super(FluidSproutConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<FluidSproutConfiguration> context) {
        FluidSproutConfiguration config = context.config();
        if (config.fluid().isSame(Fluids.EMPTY)) {
            return false;
        }

        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        int surface = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, origin.getX(), origin.getZ());
        if (origin.getY() >= surface) {
            return false;
        }

        MutableInt placed = new MutableInt();
        try (BulkSectionAccess access = new BulkSectionAccess(level)) {
            fillPocket(level, access, config, context.random(), origin, placed);
            maybeRaiseSpout(level, access, config, context.random(), origin, surface, placed);
        }
        return placed.intValue() > 0;
    }

    /** 以 origin 为球心灌一个流体球；球体直径由 {@code size} 决定。 */
    private static void fillPocket(WorldGenLevel level, BulkSectionAccess access,
                                   FluidSproutConfiguration config, RandomSource random,
                                   BlockPos origin, MutableInt placed) {
        int size = config.size().sample(random);
        int radius = Mth.ceil(size / 2.0F);
        int span = size + 1;
        int minX = origin.getX() - radius;
        int minY = origin.getY() - radius;
        int minZ = origin.getZ() - radius;

        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dxIndex = 0; dxIndex < span; dxIndex++) {
            float dx = normalize(dxIndex, span);
            if (dx * dx > 1.0F) {
                continue;
            }
            for (int dyIndex = 0; dyIndex < span; dyIndex++) {
                float dy = normalize(dyIndex, span);
                if (dx * dx + dy * dy > 1.0F) {
                    continue;
                }
                int y = minY + dyIndex;
                if (level.isOutsideBuildHeight(y)) {
                    continue;
                }
                for (int dzIndex = 0; dzIndex < span; dzIndex++) {
                    float dz = normalize(dzIndex, span);
                    if (dx * dx + dy * dy + dz * dz > 1.0F) {
                        continue;
                    }
                    placeFluid(level, access, config, cursor, minX + dxIndex, y, minZ + dzIndex, placed);
                }
            }
        }
    }

    /** 按概率从 origin 向上打一根喷泉柱；地表以下的部分额外向四邻扩展。 */
    private static void maybeRaiseSpout(WorldGenLevel level, BulkSectionAccess access,
                                        FluidSproutConfiguration config, RandomSource random,
                                        BlockPos origin, int surface, MutableInt placed) {
        if (random.nextFloat() > config.sproutChance()) {
            return;
        }

        int top = surface + config.surfaceOffset().sample(random);
        int x = origin.getX();
        int z = origin.getZ();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int y = origin.getY(); y <= top; y++) {
            placeFluid(level, access, config, cursor, x, y, z, placed);
            if (y > surface) {
                continue;
            }
            placeFluid(level, access, config, cursor, x + 1, y, z, placed);
            placeFluid(level, access, config, cursor, x - 1, y, z, placed);
            placeFluid(level, access, config, cursor, x, y, z + 1, placed);
            placeFluid(level, access, config, cursor, x, y, z - 1, placed);
        }
    }

    /** 把单个位置写成流体方块；越界或区块未加载时跳过。 */
    private static void placeFluid(WorldGenLevel level, BulkSectionAccess access,
                                   FluidSproutConfiguration config, BlockPos.MutableBlockPos cursor,
                                   int x, int y, int z, MutableInt placed) {
        cursor.set(x, y, z);
        if (!level.ensureCanWrite(cursor)) {
            return;
        }
        LevelChunkSection section = access.getSection(cursor);
        if (section == null) {
            return;
        }
        section.setBlockState(
                SectionPos.sectionRelative(x),
                SectionPos.sectionRelative(y),
                SectionPos.sectionRelative(z),
                config.fluid().defaultFluidState().createLegacyBlock(),
                false);
        level.getChunk(cursor).markPosForPostprocessing(cursor);
        placed.increment();
    }

    /** 把球体内部的索引映射到 -1..1 的归一化坐标。 */
    private static float normalize(int index, int span) {
        return index * 2.0F / span - 1.0F;
    }
}
