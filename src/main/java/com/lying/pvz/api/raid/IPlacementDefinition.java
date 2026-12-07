package com.lying.pvz.api.raid;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/**
 * 刷怪位置配置。
 *
 * <p>内置实现有三种：{@code center} 在中心附近的正方形范围内随机取值，
 * {@code outer} 在环形范围内随机取值，两者都可按 {@code ground} 把 Y 对齐到
 * {@code WORLD_SURFACE} 高度图；{@code offset} 则在固定中心上加偏移。
 * 它们都读取 {@code level.getRandom()}，因此实际只在服务端使用。
 */
public interface IPlacementDefinition {

    /** JSON 组件类型名（dispatch 的 {@code type} 字段）。 */
    String type();

    /**
     * 计算一个生成坐标。
     *
     * @param level  挑战所在世界（服务端）
     * @param origin 挑战中心，而非随机原点
     */
    BlockPos getPlacePosition(Level level, BlockPos origin);
}
