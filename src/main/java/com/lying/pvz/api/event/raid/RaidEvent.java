package com.lying.pvz.api.event.raid;

import com.lying.pvz.api.raid.IChallenge;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;

/**
 * 挑战（raid）生命周期事件的基类。
 *
 * <p>基类本身从不发布；实际发布的是三个静态子类，且都在服务端：
 * <ul>
 *   <li>{@link RaidStartEvent}：{@code ChallengeManager#create()} 将实例登记到世界数据后发布，不可取消；</li>
 *   <li>{@link RaidWinEvent}：{@code ChallengeTicker#fireWin()} 在状态已转为 VICTORY、
 *       胜利音效与挑战触发器已执行后发布；</li>
 *   <li>{@link RaidLossEvent}：{@code ChallengeTicker#fireLoss()} 在状态已标记为失败后发布，不可取消。</li>
 * </ul>
 */
public class RaidEvent extends Event {

    private final IChallenge raid;

    public RaidEvent(IChallenge raid) {
        this.raid = raid;
    }

    /**
     * 本次生命周期变化对应的挑战实例。
     */
    public IChallenge getRaid() {
        return this.raid;
    }

    /**
     * 挑战开始时触发（服务端，不可取消）。
     *
     * <p>实例已加入世界数据；取消不支持，监听方无法阻止创建。
     */
    public static class RaidStartEvent extends RaidEvent {

        public RaidStartEvent(IChallenge raid) {
            super(raid);
        }
    }

    /**
     * 挑战胜利时触发（服务端，可取消）。
     *
     * <p>取消只跳过奖励广播；挑战状态已为 VICTORY，音效与
     * {@code PvZTriggers.CHALLENGE} 已执行，均不受影响。
     */
    public static class RaidWinEvent extends RaidEvent implements ICancellableEvent {

        public RaidWinEvent(IChallenge raid) {
            super(raid);
        }
    }

    /**
     * 挑战失败时触发（服务端，不可取消）。
     *
     * <p>发布时状态已标记为失败，监听方只能观察。
     */
    public static class RaidLossEvent extends RaidEvent {

        public RaidLossEvent(IChallenge raid) {
            super(raid);
        }
    }
}
