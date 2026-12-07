package com.lying.pvz.api.content;

import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;

/**
 * 所有 PVZ 内容类型的基础契约（注册元数据）。
 *
 * <p>{@link #getID()} 是类型的唯一标识，同时也是 NeoForge 注册表中的键：
 * {@code PVZAPI.lookup()} 系列查询（如 {@code plant(id)}、{@code skill(id)}）均按它取实例。
 * 类型实例本身通常不写入 NBT / 网络；持久化的是技能等级、冷却状态等运行时数据，
 * 类型由注册表恢复。
 *
 * <p>{@link #getText()} 返回实现用 {@code Component.translatable(...)} 包装好的
 * {@link MutableComponent}，调用方直接用于显示，无需自行拼接翻译键。
 *
 * <p>本接口<b>只描述"注册内容"</b>；运行时行为契约见 {@code com.lying.pvz.api.entity}。
 */
public interface IPVZType {

    /**
     * 唯一标识，{@code namespace:path} 形式，与注册表中的键一致。
     */
    Identifier getID();

    /**
     * 命名空间（通常即 mod id），默认取 {@link #getID()} 的 namespace。
     */
    default String getModID() {
        return getID().getNamespace();
    }

    /**
     * 显示名称，已由实现包装为可翻译文本组件。
     */
    MutableComponent getText();
}