package com.lying.pvz.api.invasion;

import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

/**
 * 入侵子系统的对外 API，通过 {@code PVZAPI.invasion()} 获取（需先 bootstrap）。
 *
 * <p><b>集合返回值语义</b>：{@link #invasionTypes()} / {@link #missionTypes()}
 * 返回<b>不可变快照</b>——每次调用返回一份新 Map，调用方修改返回值不影响内部状态。
 * 入侵类型表中，同 ID 的数据包定义覆盖 API 注册定义。
 *
 * <p>{@link #registerSpawnType(Identifier, Supplier)} 在当前实现中是空操作，
 * 刷怪条目只能来自入侵类型的数据包 {@code spawns} 字段。
 */
public interface IInvasionAPI {

    /**
     * 注册入侵类型。同 ID 重复注册会覆盖旧值并打印告警。
     *
     * <p>注册项跨数据包 reload 存活；若数据包中存在同 ID 定义，则以数据包为准。
     */
    void registerInvasionType(Identifier id, Supplier<IInvasionType> factory);

    /**
     * 注册刷怪条目类型。<b>当前实现为空操作</b>，仅为 API 稳定而保留，调用无效果。
     *
     * <p>实际刷怪条目来自入侵类型数据包的 {@code spawns} 字段。
     */
    void registerSpawnType(Identifier id, Supplier<ISpawnType> factory);

    /**
     * 注册任务类型；同 ID 的已有类型会被覆盖。
     */
    void registerMissionType(Identifier id, Supplier<IMissionType> factory);

    /**
     * 玩家当前进行中的入侵；无活跃实例时返回空。
     */
    Optional<IInvasion> getInvasion(ServerPlayer player);

    /**
     * 按拥有者 UUID 查询进行中的入侵；无活跃实例时返回空。
     *
     * <p>实现忽略 {@code level} 参数——活跃表全局按 UUID 索引。
     */
    Optional<IInvasion> getInvasion(ServerLevel level, UUID owner);

    /**
     * 玩家是否存在活跃入侵实例。
     */
    boolean isInInvasion(ServerPlayer player);

    /**
     * 全部入侵类型，<b>不可变快照</b>。
     */
    Map<Identifier, IInvasionType> invasionTypes();

    /**
     * 全部任务类型，<b>不可变快照</b>。
     */
    Map<Identifier, IMissionType> missionTypes();

    /**
     * 强制开始指定 ID 的入侵。
     *
     * <p>ID 未注册或玩家已有活跃入侵时静默失败（无返回值可判断）；
     * 成功与否还受 {@code InvasionStartEvent} 取消影响。
     */
    void forceEnable(ServerPlayer player, Identifier invasionID);

    /**
     * 以 COMMAND 原因强制结束玩家当前入侵；未运行时无操作。
     */
    void forceDisable(ServerPlayer player);

    /**
     * 剩余安全天数（天）。0 表示即将或已经进入入侵风险。
     *
     * <p>每个游戏日早晨递减，归零时触发自然入侵；入侵结束后按配置重新计数。
     */
    int getSafeDaysRemaining(ServerPlayer player);
}
