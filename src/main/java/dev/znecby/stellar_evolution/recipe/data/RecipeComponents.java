package dev.znecby.stellar_evolution.recipe.data;

import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.item.ItemResource;

/**
 * 数据组件的 JSON 编解码（生化 / 裂变等家族的「同物品、不同组件」原料共用）。
 *
 * <p>JSON 形式是「组件 id → 该组件 codec 的 JSON 值」（通常是枚举名），例如：
 * <pre>
 * "components": { "stellar_evolution:leach_residue_type": "uranium" }
 * </pre>
 * 只支持<strong>新增</strong>组件，不支持移除（现有配方都用不到移除）。
 *
 * <p>解析阶段不碰注册表：编码（导出）与解析（{@link #resolve}）都只在注册表绑定之后调用。
 */
final class RecipeComponents {
    /** 导出用：把物品上的数据组件补丁编成「组件 id → JSON 文本」。 */
    static Map<String, String> encode(ItemResource resource) {
        DataComponentPatch patch = resource.getComponentsPatch();
        if (patch.isEmpty()) {
            return Map.of();
        }
        Map<String, String> map = new LinkedHashMap<>();
        for (Map.Entry<DataComponentType<?>, Optional<?>> entry : patch.entrySet()) {
            Optional<?> value = entry.getValue();
            if (value.isEmpty()) {
                throw new RecipeJsonException("暂不支持「移除数据组件」：" + entry.getKey());
            }
            Identifier id = BuiltInRegistries.DATA_COMPONENT_TYPE.getKey(entry.getKey());
            if (id == null) {
                throw new RecipeJsonException("未注册的数据组件：" + entry.getKey());
            }
            map.put(id.toString(), encodeValue(entry.getKey(), value.get()));
        }
        return Map.copyOf(map);
    }

    /** 运行时：把 JSON 里的组件补丁应用到物品上，得到带组件的资源。 */
    static ItemResource resolve(Item item, Map<String, String> components) {
        if (components.isEmpty()) {
            return ItemResource.of(item);
        }
        ItemStack stack = new ItemStack(item);
        for (Map.Entry<String, String> entry : components.entrySet()) {
            apply(stack, require(entry.getKey()), entry.getValue());
        }
        return ItemResource.of(stack);
    }

    private static <T> void apply(ItemStack stack, DataComponentType<T> type, String json) {
        Codec<T> codec = type.codec();
        if (codec == null) {
            throw new RecipeJsonException("数据组件没有持久化编解码器：" + type);
        }
        T value = codec.parse(JsonOps.INSTANCE, JsonParser.parseString(json))
                .getOrThrow(message -> new RecipeJsonException("数据组件解析失败：" + message));
        stack.set(type, value);
    }

    @SuppressWarnings("unchecked")
    private static <T> String encodeValue(DataComponentType<T> type, Object value) {
        Codec<T> codec = type.codec();
        if (codec == null) {
            throw new RecipeJsonException("数据组件没有持久化编解码器：" + type);
        }
        return codec.encodeStart(JsonOps.INSTANCE, (T) value)
                .getOrThrow(message -> new RecipeJsonException("数据组件编码失败：" + message))
                .toString();
    }

    private static DataComponentType<?> require(String raw) {
        Identifier id = Identifier.tryParse(raw);
        if (id == null) {
            throw new RecipeJsonException("非法数据组件 id：" + raw);
        }
        DataComponentType<?> type = BuiltInRegistries.DATA_COMPONENT_TYPE.getValue(id);
        if (type == null) {
            throw new RecipeJsonException("未知数据组件：" + raw);
        }
        return type;
    }

    private RecipeComponents() {}
}
