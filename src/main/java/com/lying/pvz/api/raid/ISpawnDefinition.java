package com.lying.pvz.api.raid;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;

/**
 * 单个刷怪条目配置。
 */
public interface ISpawnDefinition {

    /** JSON 组件类型名（dispatch 的 {@code type} 字段）。 */
    String type();

    /**
     * 刷怪时刻，相对于本波 RUNNING 阶段起点（该阶段开始时 tick 归零）。
     * ticker 按列表顺序处理条目，当 {@code tick >= spawnTick} 时生成。
     */
    int getSpawnTick();

    /** 数量下限，主要用于挑战信息界面显示。 */
    int getMinAmount();

    /** 数量上限，主要用于挑战信息界面显示。 */
    int getMaxAmount();

    /**
     * 服务端掷出实际生成数量；客户端禁止调用。
     */
    int rollAmount(RandomSource random);

    /**
     * 该条目的刷怪位置；返回 {@code null} 时由波次 / 挑战定义的 placement 兜底。
     */
    IPlacementDefinition getPlacement();

    /**
     * 生成实体用的 NBT。默认实现返回内部持有的 {@link CompoundTag}，
     * 调用方写入 {@code Pos} 前必须先 {@code copy()}。
     */
    CompoundTag getNBT();

    /** 要生成的实体类型。 */
    EntityType<?> getSpawnType();
}
