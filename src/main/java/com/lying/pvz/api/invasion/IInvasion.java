package com.lying.pvz.api.invasion;

import java.util.Collection;
import java.util.UUID;

/**
 * 单玩家入侵的运行时视图（服务端权威态）。
 *
 * <p>实现为 {@code common.invasion.Invasion}，由 {@code InvasionManager} 按玩家 UUID
 * 管理，同一玩家同一时刻至多一个实例。{@link #enable()} / {@link #disable()} 是自然入侵
 * 的入口：前者抽取主类型并受 {@code InvasionStartEvent} 取消约束，后者以 NATURAL 原因结束。
 *
 * <p>客户端展示态是派生的 {@code InvasionSnapshot}，不在本接口内。
 */
public interface IInvasion {

    /**
     * 所属玩家的 UUID。
     */
    UUID getOwner();

    /**
     * 当前是否处于入侵中。
     */
    boolean isRunning();

    /**
     * 本次入侵的主类型；尚未开始或已结束时可能为 {@code null}。
     */
    IInvasionType getPrimary();

    /**
     * 本次入侵抽取到的辅助类型。
     *
     * <p>实现直接返回内部集合引用；调用方只应读取，不应修改。
     */
    Collection<IInvasionType> getAssists();

    /**
     * 已触发的波次序号，从 0 开始；尚未触发任何波次时为 0。
     */
    int getWaveIndex();

    /**
     * 当前任务类型（可能为 {@code null}，如没有可用任务）。
     */
    IMissionType getMissionType();

    /**
     * 当前已完成的任务阶段数；下一个待完成的阶段号即本值（从 0 开始）。
     */
    int getMissionStage();

    /**
     * 当前任务进度值，含义随任务类型而定：
     * {@code kill} 为累计击杀数，{@code collect_sun} 为累计收集阳光，
     * {@code instant_kill} 为历史最大每秒击杀数。切换任务时归零。
     */
    int getMissionValue();

    /**
     * 自然触发入侵：按等级与权重抽取主类型，发布 {@code InvasionStartEvent}，
     * 未被取消才真正开始。已在运行中时无操作。
     */
    void enable();

    /**
     * 以 NATURAL 原因结束当前入侵；未运行时无操作。
     */
    void disable();
}
