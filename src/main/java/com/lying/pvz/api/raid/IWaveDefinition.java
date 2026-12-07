package com.lying.pvz.api.raid;

import java.util.List;

/**
 * 单个波次配置。
 *
 * <p>波次按定义顺序执行：先在 PREPARE 阶段等待 {@link #getPrepareCD()} tick，
 * 再进入 RUNNING 阶段并按 {@link ISpawnDefinition#getSpawnTick()} 逐条刷怪，
 * 持续时间上限为 {@link #getLastDuration()}。
 */
public interface IWaveDefinition {

    /** JSON 组件类型名（dispatch 的 {@code type} 字段）。 */
    String type();

    /**
     * 本波准备时间（tick）。默认实现对应 JSON {@code pre_tick}，缺省 100。
     */
    int getPrepareCD();

    /**
     * 本波持续上限（tick）。默认实现对应必填的 {@code duration}。
     */
    int getLastDuration();

    /**
     * 本波刷怪条目。默认实现要求非空；条目按列表顺序被 ticker 消费。
     */
    List<ISpawnDefinition> getSpawns();

    /**
     * 本波刷怪位置。返回 {@code null} 表示继承挑战定义级的 placement，
     * ticker 最终还会回退到 {@code CenterPlacement(1, true)}。
     */
    IPlacementDefinition getPlacement();
}
