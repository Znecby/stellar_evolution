package dev.znecby.stellar_evolution.client;

import dev.znecby.stellar_evolution.stream.StreamType;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.gui.widgets.IRecipeWidget;
import mezz.jei.api.helpers.IJeiHelpers;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenPosition;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * 通用 JEI 配方分类：<strong>左「输入」/ 右「产物」两块板的版面</strong>，槽位由 JEI 自己画（标准槽底），
 * 面板边框与文字由 {@link #draw} 用原版 {@code fill} / {@code text} 画 —— 不再依赖任何 UI 前置库。
 *
 * <p>与原先的 LDLib2 {@code ModularUIRecipeCategory} 相比，这里把「版面」抽成 {@link Layout}：
 * 各线只需给出「文字行 + 输入槽 + 输出槽」，其余排版（每行 3 格、间距、面板位置）全由本类负责。
 *
 * <p>槽位左下角内侧的小字角标（参考 GTCEu 的 {@code ContentOverlay}）：
 * 产出概率（绿→橙渐变）、不消耗（红）、流体量（白）、每刻消耗（黄 {@code /t}），
 * 由 {@link SlotBadgeWidget} 画在 JEI 槽位<strong>之上</strong>（分类的 {@code draw} 在槽位之前执行）。
 */
final class RecipePanelCategory<T> extends AbstractRecipeCategory<T> {
    /** 画布尺寸。 */
    static final int WIDTH = 150;
    static final int HEIGHT = 84;
    /** 3 行槽位（最多 9 种输入）用的画布高度：2 行文字 + 3×18 槽位 + 边距。 */
    static final int HEIGHT_THREE_ROWS = 92;

    private static final int SLOT = 18;
    private static final int SLOT_GAP = 2;
    private static final int SLOT_PITCH = SLOT + SLOT_GAP;
    private static final int SLOTS_PER_ROW = 3;
    /** 两块板的内边距。 */
    private static final int PANEL_PAD = 6;
    /** 两块板之间的空隙。 */
    private static final int PANEL_GAP = 8;
    private static final int PANEL_WIDTH = (WIDTH - PANEL_GAP) / 2;
    private static final int LINE_HEIGHT = 10;
    private static final int TEXT_COLOR = 0xFF404040;

    /** 角标字号缩放（0.5×，与 GTCEu 一致）。 */
    private static final float BADGE_SCALE = 0.5F;
    /** 角标第一行距槽位顶部的偏移（贴槽底内侧）。 */
    private static final int BADGE_BASE_Y = 13;
    /** 角标相邻两行的行距（缩小前像素）。 */
    private static final int BADGE_LINE_STEP = 5;
    private static final int COLOR_BADGE_NOT_CONSUMED = 0xFFFF0000;
    private static final int COLOR_BADGE_ADJACENT_SOURCE = 0xFF55FFFF;
    private static final int COLOR_BADGE_FLUID = 0xFFFFFFFF;
    private static final int COLOR_BADGE_PER_TICK = 0xFFFFFF00;

    private final Layout<T> layout;
    private final int height;

    RecipePanelCategory(IJeiHelpers helpers, IRecipeType<T> type, Layout<T> layout, Component title, ItemLike iconItem) {
        this(helpers, type, layout, title, iconItem, HEIGHT);
    }

    RecipePanelCategory(IJeiHelpers helpers, IRecipeType<T> type, Layout<T> layout, Component title, ItemLike iconItem,
                        int height) {
        super(type, title, helpers.getGuiHelper().createDrawableItemLike(iconItem), WIDTH, height);
        this.layout = layout;
        this.height = height;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, T recipe, IFocusGroup focuses) {
        int top = bodyTop(recipe);
        place(builder, layout.inputs(recipe), RecipeIngredientRole.INPUT, 0, top);
        place(builder, layout.outputs(recipe), RecipeIngredientRole.OUTPUT, PANEL_WIDTH + PANEL_GAP, top);
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, T recipe, IFocusGroup focuses) {
        // 分类 draw() 在 JEI 槽位之前执行；角标要盖在槽位 / 物品 / 流体上，只能放进 recipe widget。
        builder.addWidget(new SlotBadgeWidget(recipe));
    }

    @Override
    public void draw(T recipe, IRecipeSlotsView slots, GuiGraphicsExtractor graphics, double mouseX, double mouseY) {
        int top = bodyTop(recipe);
        int bodyHeight = height - top;
        outline(graphics, 0, top, PANEL_WIDTH, bodyHeight);
        outline(graphics, PANEL_WIDTH + PANEL_GAP, top, PANEL_WIDTH, bodyHeight);

        int y = 1;
        for (Component line : layout.lines(recipe)) {
            graphics.text(Minecraft.getInstance().font, line, 2, y, TEXT_COLOR, false);
            y += LINE_HEIGHT;
        }
    }

    /** 槽位角标绘制器：覆盖整张画布，在 JEI 槽位之后执行。 */
    private final class SlotBadgeWidget implements IRecipeWidget {
        private final T recipe;

        private SlotBadgeWidget(T recipe) {
            this.recipe = recipe;
        }

        @Override
        public ScreenPosition getPosition() {
            return new ScreenPosition(0, 0);
        }

        @Override
        public void drawWidget(GuiGraphicsExtractor graphics, double mouseX, double mouseY) {
            int top = bodyTop(recipe);
            drawPanelBadges(graphics, layout.inputs(recipe), 0, top);
            drawPanelBadges(graphics, layout.outputs(recipe), PANEL_WIDTH + PANEL_GAP, top);
        }
    }

    /** 在每块板的槽位左下角内侧画角标（自下而上叠行）。 */
    private static void drawPanelBadges(GuiGraphicsExtractor graphics, List<Ingredient> ingredients,
                                        int panelX, int top) {
        Font font = Minecraft.getInstance().font;
        for (int i = 0; i < ingredients.size(); i++) {
            List<Badge> badges = ingredients.get(i).badges();
            if (badges.isEmpty()) {
                continue;
            }
            int x = panelX + PANEL_PAD + (i % SLOTS_PER_ROW) * SLOT_PITCH;
            int y = top + PANEL_PAD + (i / SLOTS_PER_ROW) * SLOT_PITCH;
            graphics.pose().pushMatrix();
            graphics.pose().scale(BADGE_SCALE, BADGE_SCALE);
            for (int line = 0; line < badges.size(); line++) {
                Badge badge = badges.get(line);
                int screenY = y + BADGE_BASE_Y - line * BADGE_LINE_STEP;
                graphics.text(font, badge.text(), (x + 1) * 2, screenY * 2, badge.color(), true);
            }
            graphics.pose().popMatrix();
        }
    }

    /** 正文（槽位）区域的顶部：文字行数 × 行高 + 2px 间隙。 */
    private int bodyTop(T recipe) {
        return layout.lines(recipe).size() * LINE_HEIGHT + 2;
    }

    /**
     * 按分类里<strong>实际配方</strong>算所需高度：文字行 + 最多的一侧槽位行数。
     *
     * <p>JEI 的 {@code getHeight()} 是 final，只能在构造时给定；固定 84 在「4 行文字 + 2 行槽位」
     * 时会让第二行槽位压到面板底边上（对撞机批量配方的黑线）。用这个方法按分类取最大值，
     * 既不全局加高，也不会再出现槽位溢出。
     */
    static <T> int heightFor(Layout<T> layout, List<T> recipes) {
        int needed = HEIGHT;
        for (T recipe : recipes) {
            int lines = layout.lines(recipe).size();
            int rows = Math.max(rows(layout.inputs(recipe).size()), rows(layout.outputs(recipe).size()));
            int content = lines * LINE_HEIGHT + 2;
            if (rows > 0) {
                content += PANEL_PAD + (rows - 1) * SLOT_PITCH + SLOT + PANEL_PAD;
            }
            needed = Math.max(needed, content);
        }
        return needed;
    }

    private static int rows(int count) {
        return count <= 0 ? 0 : (count + SLOTS_PER_ROW - 1) / SLOTS_PER_ROW;
    }

    private static void place(IRecipeLayoutBuilder builder, List<Ingredient> ingredients,
                              RecipeIngredientRole role, int panelX, int top) {
        for (int i = 0; i < ingredients.size(); i++) {
            int x = panelX + PANEL_PAD + (i % SLOTS_PER_ROW) * SLOT_PITCH;
            int y = top + PANEL_PAD + (i / SLOTS_PER_ROW) * SLOT_PITCH;
            Ingredient ingredient = ingredients.get(i);
            IRecipeSlotBuilder slot = builder.addSlot(role, x, y).setStandardSlotBackground();
            if (!ingredient.itemList().isEmpty()) {
                slot.addItemStacks(ingredient.itemList());   // 标签：JEI 一个槽内轮换显示全部成员
            } else if (!ingredient.item().isEmpty()) {
                slot.add(ingredient.item());
            } else if (!ingredient.fluid().isEmpty()) {
                FluidStack fluid = ingredient.fluid();
                slot.add(fluid.getFluid(), fluid.getAmount());
                slot.setFluidRenderer(fluid.getAmount(), true, 16, 16);
            } else if (ingredient.stream() != null) {
                slot.add(StreamJeiPlugin.TYPE, ingredient.stream());
            }
            if (ingredient.chance() < 1.0D) {
                int percent = (int) Math.round(ingredient.chance() * 100);
                slot.addRichTooltipCallback((slotView, tooltip) ->
                        tooltip.add(Component.translatable("stellar_evolution.jei.output_chance", percent)));
            }
            if (ingredient.mark() == SlotMark.CATALYST) {
                slot.addRichTooltipCallback((slotView, tooltip) ->
                        tooltip.add(Component.translatable("stellar_evolution.jei.not_consumed_tooltip")));
            } else if (ingredient.mark() == SlotMark.ADJACENT_SOURCE) {
                slot.addRichTooltipCallback((slotView, tooltip) ->
                        tooltip.add(Component.translatable("stellar_evolution.jei.adjacent_source_tooltip")));
            }
            if (ingredient.perTick() && !ingredient.fluid().isEmpty()) {
                int amount = ingredient.fluid().getAmount();
                slot.addRichTooltipCallback((slotView, tooltip) ->
                        tooltip.add(Component.translatable("stellar_evolution.jei.per_tick_tooltip", amount)));
            }
            if (ingredient.stream() != null && ingredient.streamRate() > 0.0D) {
                String rate = formatNumber(ingredient.streamRate());
                if (role == RecipeIngredientRole.INPUT) {
                    String required = formatNumber(ingredient.streamRequired());
                    slot.addRichTooltipCallback((slotView, tooltip) ->
                            tooltip.add(Component.translatable("stellar_evolution.jei.stream_input_tooltip",
                                    rate, required)));
                } else {
                    slot.addRichTooltipCallback((slotView, tooltip) ->
                            tooltip.add(Component.translatable("stellar_evolution.jei.stream_output_tooltip",
                                    rate)));
                }
            }
        }
    }

    /** 1px 描边（面板只画边框，避免盖住 JEI 自己画的槽位）。 */
    private static void outline(GuiGraphicsExtractor graphics, int x, int y, int w, int h) {
        int color = 0xFF373737;
        graphics.fill(x, y, x + w, y + 1, color);
        graphics.fill(x, y + h - 1, x + w, y + h, color);
        graphics.fill(x, y, x + 1, y + h, color);
        graphics.fill(x + w - 1, y, x + w, y + h, color);
    }

    /** 流体量紧凑写法：< 1 桶写「NmB」，整桶起换算成 B 并去掉末尾 0（1440 → 1.44B，1000 → 1B）。 */
    private static String formatAmount(int amount) {
        if (amount < 1000) {
            return amount + "mB";
        }
        return BigDecimal.valueOf(amount, 3).stripTrailingZeros().toPlainString() + "B";
    }

    /** 数值显示：整数去掉小数点，小数原样输出（5 → 5，1.2 → 1.2，0.4 → 0.4）。 */
    private static String formatNumber(double value) {
        if (Math.abs(value - Math.rint(value)) < 1.0E-6D) {
            return Long.toString(Math.round(value));
        }
        return Double.toString(value);
    }

    /** GTCEu 概率着色：色相 29（红橙）→ 167（青绿），饱和度 100%、亮度 50%。 */
    private static int chanceColor(double chance) {
        double clamped = Math.max(0.0D, Math.min(1.0D, chance));
        float hue = (float) (29.0D + (167.0D - 29.0D) * clamped) / 360.0F;
        int r = (int) (hueChannel(0.0F, 1.0F, hue + 1.0F / 3.0F) * 255.0F);
        int g = (int) (hueChannel(0.0F, 1.0F, hue) * 255.0F);
        int b = (int) (hueChannel(0.0F, 1.0F, hue - 1.0F / 3.0F) * 255.0F);
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    private static float hueChannel(float p, float q, float hue) {
        float h = hue;
        if (h < 0.0F) {
            h += 1.0F;
        }
        if (h > 1.0F) {
            h -= 1.0F;
        }
        if (6.0F * h < 1.0F) {
            return p + (q - p) * 6.0F * h;
        }
        if (2.0F * h < 1.0F) {
            return q;
        }
        if (3.0F * h < 2.0F) {
            return p + (q - p) * 6.0F * ((2.0F / 3.0F) - h);
        }
        return p;
    }

    /** 槽位角标：文字 + 颜色。 */
    record Badge(Component text, int color) {}

    /** 槽位标记：不消耗的催化剂 / 造石机的相邻流体源。 */
    enum SlotMark {
        NONE, CATALYST, ADJACENT_SOURCE
    }

    /**
     * 一格配方料：物品 / 物品列表（标签）/ 流体 / 粒子流（四者取其一）。
     *
     * @param chance         &lt; 1 时槽位左下角标概率（tooltip 同步提示「产出概率」）
     * @param mark           输入标记：模具 / 催化剂「不消耗」，造石机相邻流体「相邻源」
     * @param perTick        每刻消耗的流体：流体量上方再加一行「/t」
     * @param streamRate     粒子流速率（单位/t）：0 = 不显示角标
     * @param streamRequired 输入粒子流的缓冲单位数（对撞 / 辐照门槛）；输出流为 0
     */
    record Ingredient(ItemStack item, FluidStack fluid, StreamType stream, List<ItemStack> itemList,
                      double chance, SlotMark mark, boolean perTick, double streamRate, double streamRequired) {
        static Ingredient item(ItemStack stack) {
            return new Ingredient(stack, FluidStack.EMPTY, null, List.of(), 1.0D, SlotMark.NONE, false, 0.0D, 0.0D);
        }

        /** 概率产物（仅输出槽）：tooltip 里标注「产出概率 x%」。 */
        static Ingredient item(ItemStack stack, double chance) {
            return new Ingredient(stack, FluidStack.EMPTY, null, List.of(), chance, SlotMark.NONE, false,
                    0.0D, 0.0D);
        }

        /** 不消耗的输入（模具 / 催化剂）：角标「不消耗」。 */
        static Ingredient catalyst(ItemStack stack) {
            return new Ingredient(stack, FluidStack.EMPTY, null, List.of(), 1.0D, SlotMark.CATALYST, false,
                    0.0D, 0.0D);
        }

        /** 标签输入：一个槽里轮换显示全部成员。 */
        static Ingredient items(List<ItemStack> stacks) {
            return new Ingredient(ItemStack.EMPTY, FluidStack.EMPTY, null, List.copyOf(stacks), 1.0D,
                    SlotMark.NONE, false, 0.0D, 0.0D);
        }

        static Ingredient fluid(FluidStack stack) {
            return new Ingredient(ItemStack.EMPTY, stack, null, List.of(), 1.0D, SlotMark.NONE, false, 0.0D, 0.0D);
        }

        /** 每刻消耗的流体：槽位显示流体量 + 「/t」。 */
        static Ingredient fluidPerTick(FluidStack stack) {
            return new Ingredient(ItemStack.EMPTY, stack, null, List.of(), 1.0D, SlotMark.NONE, true, 0.0D, 0.0D);
        }

        /** 相邻流体源方块（造石机）：只标「相邻源」，不显示虚拟的量。 */
        static Ingredient adjacentFluid(FluidStack stack) {
            return new Ingredient(ItemStack.EMPTY, stack, null, List.of(), 1.0D, SlotMark.ADJACENT_SOURCE, false,
                    0.0D, 0.0D);
        }

        /** 输出粒子流：角标显示速率 + 「/t」。 */
        static Ingredient stream(StreamType type, double rate) {
            return new Ingredient(ItemStack.EMPTY, FluidStack.EMPTY, type, List.of(), 1.0D, SlotMark.NONE, false,
                    rate, 0.0D);
        }

        /** 输入粒子流：角标显示每刻需求 + 「/t」，tooltip 另写需缓冲的单位数。 */
        static Ingredient stream(StreamType type, double rate, double required) {
            return new Ingredient(ItemStack.EMPTY, FluidStack.EMPTY, type, List.of(), 1.0D, SlotMark.NONE, false,
                    rate, required);
        }

        /** 槽位左下角自下而上的角标：流体量 / 粒子速率 → 概率 → 不消耗 / 相邻源 → /t。 */
        List<Badge> badges() {
            List<Badge> out = new ArrayList<>();
            if (!fluid().isEmpty() && mark() == SlotMark.NONE) {
                out.add(new Badge(Component.literal(formatAmount(fluid().getAmount())), COLOR_BADGE_FLUID));
            }
            if (chance() < 1.0D) {
                out.add(new Badge(Component.literal(Math.round(chance() * 100.0D) + "%"), chanceColor(chance())));
            }
            if (stream() != null && streamRate() > 0.0D) {
                out.add(new Badge(Component.literal(formatNumber(streamRate())), COLOR_BADGE_FLUID));
                out.add(new Badge(Component.translatable("stellar_evolution.jei.slot_per_tick"),
                        COLOR_BADGE_PER_TICK));
            }
            if (mark() == SlotMark.CATALYST) {
                out.add(new Badge(Component.translatable("stellar_evolution.jei.slot_not_consumed"),
                        COLOR_BADGE_NOT_CONSUMED));
            } else if (mark() == SlotMark.ADJACENT_SOURCE) {
                out.add(new Badge(Component.translatable("stellar_evolution.jei.slot_adjacent_source"),
                        COLOR_BADGE_ADJACENT_SOURCE));
            }
            if (perTick()) {
                out.add(new Badge(Component.translatable("stellar_evolution.jei.slot_per_tick"),
                        COLOR_BADGE_PER_TICK));
            }
            return out;
        }
    }

    /** 一条配方的版面数据。 */
    interface Layout<T> {
        /** 顶部文字行（条件 / 时长），可以没有。 */
        default List<Component> lines(T recipe) {
            return List.of();
        }

        List<Ingredient> inputs(T recipe);

        List<Ingredient> outputs(T recipe);
    }
}
