package com.lying.pvz.api.raid;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;

/**
 * 一个正在运行的挑战（raid）实例。
 *
 * <p>本接口是 {@code RaidEvent} 的事件参数类型，也是 {@link IRaidAPI} 查询方法的返回类型。
 * 实现层不应向调用方泄漏具体的 {@code ChallengeInstance} 类。
 *
 * <p>实例仅存在于服务端，由 {@code ChallengeTicker} 驱动，
 * 经 {@code ChallengeData} 按维度保存并支持快照恢复。
 */
public interface IChallenge {

    /**
     * 挑战类型 ID，即数据包文件路径
     * （{@code data/<namespace>/challenges/<path>.json}），
     * 由加载器在解析完成后注入，不是 JSON 内的字段。
     */
    Identifier getID();

    /**
     * 显示名称。
     *
     * <p>当前实现返回 {@link IChallengeDefinition#getTitle()} 的副本，
     * 而不是按 ID 拼翻译键。
     */
    MutableComponent getName();

    /**
     * 挑战中心位置。刷怪坐标以此为中心推导，胜利奖励礼盒也生成在这里。
     */
    BlockPos getCenter();

    /**
     * 所在世界。挑战仅存在于服务端。
     */
    ServerLevel getWorld();

    /**
     * 本实例绑定的挑战定义（数据包数据）。
     */
    IChallengeDefinition getDefinition();
}
