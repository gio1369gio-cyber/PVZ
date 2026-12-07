package com.lying.pvz.api.event.mission;

import com.lying.pvz.api.invasion.IMissionType;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.Event;

/**
 * 入侵任务阶段完成事件（服务端，不可取消）。
 *
 * <p>由 {@code Invasion#tickMission()} 每 20 tick 检查一次；达到阈值后先调用
 * {@code IMissionType#onStageComplete} 并发放默认奖励，再发布本事件，最后向客户端
 * 发送 {@code MissionStagePayload}。同一 tick 连续跨过多级时，每级各发布一次。
 *
 * <p>发布时阶段尚未推进：{@link #getStage()} 是刚完成的阶段号（从 0 开始），
 * {@link #getType()} 是被完成的任务类型。若该任务已全部完成，紧随本事件之后
 * 任务会被替换为新抽取的类型并归零。
 */
public class MissionStageCompleteEvent extends Event {

    private final ServerPlayer player;
    private final IMissionType type;
    private final int stage;

    public MissionStageCompleteEvent(ServerPlayer player, IMissionType type, int stage) {
        this.player = player;
        this.type = type;
        this.stage = stage;
    }

    /**
     * 完成阶段的玩家。
     */
    public ServerPlayer getPlayer() {
        return player;
    }

    /**
     * 被完成的任务类型。
     */
    public IMissionType getType() {
        return type;
    }

    /**
     * 刚完成的阶段号，从 0 开始。
     */
    public int getStage() {
        return stage;
    }
}
