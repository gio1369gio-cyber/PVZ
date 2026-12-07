package com.lying.pvz.api.entity;

import net.minecraft.network.chat.MutableComponent;

/**
 * 图鉴条目名称。
 *
 * <p>每条属性以 {@code Pair<IAlmanacEntry, Number>} 传入
 * {@code IPAZEntity#addAlmanacEntries(List)}：本接口提供已翻译好的名称，
 * {@code Number} 是对应数值。{@code AlmanacScreen} 每帧重建条目列表，按
 * “{@code <名称> : <数值>}”渲染；Float / Double 保留两位小数，其余按 long 取整。
 *
 * <p>内置实现为 {@code PAZAlmanacs} 枚举，翻译键为 {@code almanac.pvz.<小写枚举名>}。
 */
public interface IAlmanacEntry {

    /** 图鉴条目的显示名称（已含翻译）。 */
    MutableComponent getText();
}
