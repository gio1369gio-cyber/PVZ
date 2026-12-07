package com.lying.pvz.api.entity.ability;

/**
 * 会睡觉的植物。蘑菇白天睡觉是 PVZ 核心机制，用咖啡豆唤醒。
 *
 * <p>接口本身不提供 {@link #shouldSleepNow()} 的默认实现：
 * {@code PlantEntity} 按 {@code PlantTrait.SHROOM && level.isBrightOutside()} 实现，
 * 非蘑菇植物因此默认不睡。扩展玩法可覆写该方法让其他植物也睡。
 */
public interface ICanSleep {

    /** 当前是否应进入睡眠（蘑菇 + 白天）。 */
    boolean shouldSleepNow();

    /**
     * 当前是否在睡眠中。接口默认返回 {@code false}；
     * {@code PlantEntity} 覆写为读取 {@code isPlantSleeping()} 状态。
     */
    default boolean isSleeping() {
        return false;
    }
}