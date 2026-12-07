package com.lying.pvz.api.event.invasion;

import com.lying.pvz.api.invasion.IInvasionType;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;

/**
 * 入侵开始事件（服务端，可取消）。
 *
 * <p>在 {@code Invasion#enable()} 自动抽出主类型之后、{@code resetState()} 之前发布；
 * {@code Invasion#forceEnableWith()} 强制开始时也会发布。取消后不会进入 running 状态、
 * 不会排定波次、不会发送客户端包或提示，也不会清零安全天数。
 *
 * <p>{@link #getType()} 是本次入侵的主类型（自动抽取或强制指定）；
 * 辅助类型在 {@code resetState()} 中另行抽取，不在本事件内。
 */
public class InvasionStartEvent extends Event implements ICancellableEvent {

    private final ServerPlayer player;
    private final IInvasionType type;

    public InvasionStartEvent(ServerPlayer player, IInvasionType type) {
        this.player = player;
        this.type = type;
    }

    /**
     * 触发入侵的玩家。
     */
    public ServerPlayer getPlayer() {
        return player;
    }

    /**
     * 本次入侵的主类型。
     */
    public IInvasionType getType() {
        return type;
    }
}
