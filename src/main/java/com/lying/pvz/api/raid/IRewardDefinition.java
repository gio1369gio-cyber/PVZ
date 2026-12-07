package com.lying.pvz.api.raid;

import net.minecraft.server.level.ServerPlayer;

/**
 * 挑战胜利奖励配置。
 *
 * <p>调用顺序由 {@code ChallengeInstance#broadcastReward} 固定：
 * 先对 boss bar 中的每位玩家调用一次 {@link #reward(ServerPlayer)}，
 * 再调用一次 {@link #rewardGlobally(IChallenge)}。奖励只在胜利时发放，
 * 且 {@code RaidWinEvent} 被取消时整轮跳过。
 *
 * <p>内置实现分工：{@code unlocks} / {@code advancements} 只实现逐玩家奖励；
 * {@code items} 只实现全局奖励，在挑战中心生成一个礼盒实体。
 */
public interface IRewardDefinition {

    /** JSON 组件类型名（dispatch 的 {@code type} 字段）。 */
    String type();

    /**
     * 对单个参与玩家发放奖励。
     */
    void reward(ServerPlayer player);

    /**
     * 发放一次全局奖励，可借助 {@code challenge} 取得世界和中心位置。
     */
    void rewardGlobally(IChallenge challenge);
}
