package com.lying.pvz.api.event.lottery;

import com.lying.pvz.api.lottery.LotteryResult;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.Event;
import org.jspecify.annotations.Nullable;

import java.util.Optional;

/**
 * 老虎机抽奖判定事件（服务端，不可取消）。
 *
 * <p>{@code SlotMachineBlockEntity#checkResult()} 在转停后判定三格结果并发布本事件；
 * 未中奖同样发布（{@code result} 为 {@link LotteryResult#miss()}）。事件在奖励发放
 * 之前发布，但因不可取消，监听方不能阻止奖励。
 *
 * <p>奖池条目越界或奖池为空导致本轮作废时，不发布本事件。
 *
 * <p><b>无玩家场景</b>：启动者已离线或方块未记录启动者时 {@link #getPlayer()} 返回空；
 * 当前代码没有红石 / 命令触发老虎机的路径。
 */
public class LotteryEvent extends Event {

    private final Level level;
    private final BlockPos pos;
    private final Identifier lotteryId;
    private final LotteryResult result;
    private final @Nullable Player player;

    public LotteryEvent(Level level, BlockPos pos, Identifier lotteryId,
                        LotteryResult result, @Nullable Player player) {
        this.level = level;
        this.pos = pos;
        this.lotteryId = lotteryId;
        this.result = result;
        this.player = player;
    }

    /**
     * 老虎机所在世界（服务端）。
     */
    public Level getLevel() {
        return this.level;
    }

    /**
     * 老虎机自身方块位置。若要取方块实体，监听方自行调用
     * {@code level.getBlockEntity(pos)}。
     */
    public BlockPos getPos() {
        return this.pos;
    }

    /**
     * 奖池标识，对应 {@code data/<ns>/lotterys/*.json} 的文件名。
     */
    public Identifier getLotteryId() {
        return this.lotteryId;
    }

    /**
     * 本次判定结果；未中奖时为 {@link LotteryResult#miss()}。
     */
    public LotteryResult getResult() {
        return this.result;
    }

    /**
     * 是否中奖，等价于 {@link LotteryResult#win()}。
     */
    public boolean isWin() {
        return this.result.win();
    }

    /**
     * 连中次数：0 表示未中奖。当前判定只会产生 0 / 1 / 3，
     * {@link LotteryResult} 中的 2 是预留值。
     */
    public int getCount() {
        return this.result.count();
    }

    /**
     * 启动抽奖的玩家；启动者离线或未记录启动时返回空。
     */
    public Optional<Player> getPlayer() {
        return Optional.ofNullable(this.player);
    }
}
