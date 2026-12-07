package com.lying.pvz.api.lottery;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import org.jspecify.annotations.Nullable;

/**
 * 奖池中的一个条目。
 *
 * <p><b>为什么不直接存 {@link ItemStack}</b>：数据包重载时
 * {@code SimplePreparableReloadListener.apply()} 阶段 {@code Holder<Item>} 的组件表尚未绑定，
 * {@code new ItemStack(holder)} 会抛 {@code "Components not bound yet"}。
 * 因此这里只保存构造参数，实际构造推迟到 {@link #createStack()}。
 *
 * <p>{@code kind} 决定奖励类型；{@code weight} 是 {@code WeightList} 的累加权重，
 * 越大越容易被抽中（数据包 {@code weight} 缺省 10，自动生成的卡片固定 10）。
 *
 * <p>{@code itemHolder} / {@code nbt} 只在 {@link SlotKind#ITEM} 时有意义：
 * 非 ITEM 条目一律传 {@code null}，数据包里给非 ITEM 写的 {@code nbt} 会被忽略。
 *
 * <p>{@code identity} 目前<b>没有任何读取方</b>，数据包也不提供该字段，
 * 现有构造路径都填 {@code ""}。按原设计它用于区分"同物品不同效果"
 * （如加速蘑菇卡与普通蘑菇卡），目前仅作预留。
 *
 * @param kind       条目类型
 * @param itemHolder 物品 Holder，仅 ITEM 可非空
 * @param nbt        附加 NBT，仅 ITEM 可非空
 * @param weight     抽取权重
 * @param identity   身份标记，当前未使用
 */
public record SlotEntry(
        SlotKind kind,
        @Nullable Holder<Item> itemHolder,
        @Nullable CompoundTag nbt,
        int weight,
        String identity
) {

    /** 非 ITEM 条目：无物品、无 NBT，identity 为空串。 */
    public SlotEntry(SlotKind kind, int weight) {
        this(kind, null, null, weight, "");
    }

    /** ITEM 条目：无 NBT，identity 为空串。 */
    public SlotEntry(SlotKind kind, Holder<Item> itemHolder, int weight) {
        this(kind, itemHolder, null, weight, "");
    }

    /**
     * 构造实际 {@link ItemStack}。
     *
     * <p>只能在组件已绑定的阶段（渲染 / 发放）调用；不要在数据包 {@code apply()} 阶段调用。
     * 非 ITEM 条目或 {@code itemHolder} 缺失时返回 {@code null}。
     * 非空 {@code nbt} 会先 {@code copy()} 再写入 {@code CUSTOM_DATA} 组件，
     * 避免外部改动 record 里的 NBT 影响已发放的物品。
     *
     * <p>返回的是<b>新的</b>物品栈；三连奖励需要发放多份时由调用方自行 {@code copy()}。
     *
     * @return 非 ITEM 条目返回 {@code null}，ITEM 条目返回新构造的物品栈
     */
    @Nullable
    public ItemStack createStack() {
        if (kind != SlotKind.ITEM || itemHolder == null) {
            return null;
        }
        final ItemStack stack = new ItemStack(itemHolder);
        if (nbt != null && !nbt.isEmpty()) {
            // 复制一份 NBT，避免外部持有/修改 record 字段影响已发出的 stack
            stack.set(DataComponents.CUSTOM_DATA, CustomData.of(nbt.copy()));
        }
        return stack;
    }
}
