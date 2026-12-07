package com.lying.pvz.api.transaction;

import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * 商店商品的"种类"：决定展示图标与描述、玩家资格校验，以及购买后的交付方式。
 *
 * <p>{@link GoodType} 只保存 {@code kind} 加价格/权重/库存等通用字段；
 * "这一类商品究竟是什么"由本接口的实现决定。内置实现以 {@link #type()} 为键注册到
 * {@code TransactionCodecs}，数据包通过 {@code "type"} 字段走 codec dispatch 选取。
 */
public interface GoodKind {

    /** codec dispatch 键，在实现注册表内唯一；内置值为 {@code item} / {@code energy} / {@code slot} / {@code money}。 */
    String type();

    /**
     * 生成用于 GUI 图标与交付的栈。
     *
     * <p>内置实现中，物品类每次返回全新栈（避免交付槽与展示共用同一实例），
     * 无实物的种类（能量/卡槽/金钱）返回 {@link ItemStack#EMPTY}。
     */
    ItemStack createStack(HolderLookup.Provider registries);

    /**
     * 返回该商品的 GUI 展示描述。
     *
     * <p>入参是 {@link #createStack} 生成的代表栈：物品类直接取
     * {@link ItemStack#getHoverName()}；无实物的种类忽略该栈，返回固定翻译文本。
     */
    Component describe(ItemStack stack);

    /**
     * 展示排序优先级，越大越靠前；默认 {@code 0}。
     * GUI 按此值降序排列，内置值为能量 100、金钱 95、卡槽 90、物品 10。
     */
    default int priority() { return 0; }

    /**
     * 该种类对指定玩家当前是否可见且可购买；默认 {@code true}。
     * 内置的等级递增类商品用它限制"仅当玩家处于前一级时"才可出现。
     */
    default boolean isValidFor(Player player) { return true; }
}