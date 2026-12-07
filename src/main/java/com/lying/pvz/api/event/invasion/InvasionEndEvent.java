package com.lying.pvz.api.event.invasion;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.Event;

/**
 * 入侵结束事件（服务端，不可取消）。
 *
 * <p>由 {@code Invasion#disableWith(Reason)} 发布，发布时 running 已置 false、
 * 入侵怪物的隐身 / 雾隐效果已清除、活跃实例已移除、快照已发布、客户端结束包已发送，
 * 但安全天数尚未重置。监听方只能观察。
 *
 * <p><b>持久化警告</b>：{@link Reason} 的 {@code ordinal()} 会写入
 * {@code InvasionStatePayload} 的网络流，新增原因只能追加在末尾。
 */
public class InvasionEndEvent extends Event {

    /**
     * 结束原因。
     */
    public enum Reason {
        /**
         * 波次全部触发、场上入侵怪物清空并持续 100 tick 宽限后结束（玩家获胜）；
         * 客户端据此播放胜利音效。
         */
        VICTORY,
        /**
         * 非战斗性被动结束：和平难度、服务器停止 / 批量清理
         * （{@code InvasionManager#clearAll}）。玩家登出与切换维度分别有独立原因。
         */
        NATURAL,
        /**
         * 玩家登出（{@code InvasionManager#handlePlayerLogout}）。
         */
        LOGOUT,
        /**
         * 命令或 API 强制结束（{@code forceDisable}）。
         */
        COMMAND,
        /**
         * 玩家切换维度离开当前世界（{@code InvasionManager#handlePlayerDimensionChange}）。
         */
        DIMENSION,
        /**
         * 波次刷完后残留怪物长时间未清，系统先清场再强制结束。
         */
        TIMEOUT
    }

    private final ServerPlayer player;
    private final Reason reason;

    public InvasionEndEvent(ServerPlayer player, Reason reason) {
        this.player = player;
        this.reason = reason;
    }

    /**
     * 结束入侵的玩家。
     */
    public ServerPlayer getPlayer() {
        return player;
    }

    /**
     * 结束原因。
     */
    public Reason getReason() {
        return reason;
    }
}
