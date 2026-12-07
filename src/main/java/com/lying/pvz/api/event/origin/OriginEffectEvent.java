package com.lying.pvz.api.event.origin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;

/**
 * 起源方块辐射转化事件（服务端，可取消）。
 *
 * <p>{@code OriginBlock#randomTick} 按配置的概率遍历以自身为中心的 3×3×3 区域；
 * 对每个命中辐射映射表的候选方块单独发布本事件。取消后该方块不会被转化为
 * 对应精华矿，其他候选方块不受影响。
 *
 * <p><b>注意</b>：{@link #getPos()} 是<b>被检查的候选方块</b>位置，
 * 不是起源方块自身的位置。
 */
public class OriginEffectEvent extends Event implements ICancellableEvent {

    private final Level level;
    private final BlockPos pos;

    public OriginEffectEvent(Level level, BlockPos pos) {
        this.level = level;
        this.pos = pos;
    }

    /**
     * 被检查的候选方块位置（非起源方块位置）。
     */
    public BlockPos getPos() {
        return this.pos;
    }

    /**
     * 候选方块所在的服务端世界。
     */
    public Level getLevel() {
        return this.level;
    }
}
