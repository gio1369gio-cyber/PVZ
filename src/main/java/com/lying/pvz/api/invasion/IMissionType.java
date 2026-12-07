package com.lying.pvz.api.invasion;

import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

/**
 * 入侵期间的任务类型。
 *
 * <p>内置实现由 {@code MissionTypes} 提供（{@code kill} / {@code instant_kill} /
 * {@code collect_sun}），第三方可通过 {@code IInvasionAPI#registerMissionType} 注册。
 * 每次入侵开始时按 {@link #getWeight()} 加权抽取一个类型；进度由 {@code Invasion}
 * 本地维护，每 20 tick 检查是否达到下一阶段阈值。
 */
public interface IMissionType {

    /**
     * 唯一标识。内置任务使用 {@code pvz} 命名空间。
     */
    Identifier getID();

    /**
     * 显示名称（已含翻译与样式）。
     */
    MutableComponent getName();

    /**
     * 阶段总数。合法阶段号为 {@code [0, getMaxStage())}。
     */
    int getMaxStage();

    /**
     * 指定阶段所需的进度值。内置实现在阶段号越界时返回 {@link Integer#MAX_VALUE}。
     *
     * @param stage 阶段号，从 0 开始
     */
    int getRequiredValue(int stage);

    /**
     * 抽取权重，越大越容易被选中；实现内部按 {@code max(1, 本值)} 参与累加。
     */
    int getWeight();

    /**
     * 阶段完成时回调（服务端），默认空实现。
     *
     * <p>调用顺序：本方法 → {@code MissionTypes.defaultReward} →
     * {@code MissionStageCompleteEvent} → 客户端 {@code MissionStagePayload}。
     */
    default void onStageComplete(ServerPlayer player, int stage) {
    }
}
