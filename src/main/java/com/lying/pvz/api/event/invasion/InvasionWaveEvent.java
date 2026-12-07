package com.lying.pvz.api.event.invasion;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;

/**
 * 入侵波次触发事件（服务端，可取消）。
 *
 * <p>在 {@code Invasion#tick()} 到达波次时间点、实际刷怪之前发布。取消后本波不刷怪、
 * 也不会向客户端发送 {@code InvasionWavePayload.Phase.TRIGGERED}；但波次索引仍会推进，
 * 本波不会在下一 tick 重试。
 *
 * <p>波次预告（{@code Phase.WARNING}）走独立的通知路径，既不发布本事件也不可取消。
 */
public class InvasionWaveEvent extends Event implements ICancellableEvent {

    private final ServerPlayer player;
    private final int waveIndex;

    public InvasionWaveEvent(ServerPlayer player, int waveIndex) {
        this.player = player;
        this.waveIndex = waveIndex;
    }

    /**
     * 触发入侵的玩家。
     */
    public ServerPlayer getPlayer() {
        return player;
    }

    /**
     * 刚到达时间点的波次序号，从 0 开始。
     */
    public int getWaveIndex() {
        return waveIndex;
    }
}
