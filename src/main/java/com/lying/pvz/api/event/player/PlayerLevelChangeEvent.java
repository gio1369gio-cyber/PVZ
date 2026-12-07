package com.lying.pvz.api.event.player;

import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/**
 * 玩家树等级变化事件（服务端，不可取消）。
 *
 * <p>由 {@code PlayerDataManager#addTreeXp} 在 XP 溢出升级时发布：新等级已写入、
 * 槽位数已按新等级更新、{@code PvZTriggers.TREE_LEVEL} 已触发。一次加 XP 跨多级时
 * 逐级各发布一次。
 *
 * <p>目前只有升级路径会发布本事件；降级分支只清空 XP、不改等级。
 * 因此 {@link #isLevelUp()} 在现有调用中恒为 {@code true}，保留该判断便于未来扩展。
 *
 * <p>内置监听 {@code PvZPlayerEvents#onPlayerTreeLevelUp} 会解锁植物 / 僵尸、
 * 播放提示音并增加 3 点抽奖概率。
 */
public class PlayerLevelChangeEvent extends PlayerEvent {

    private final int oldLevel;
    private final int newLevel;

    public PlayerLevelChangeEvent(Player player, int oldLevel, int newLevel) {
        super(player);
        this.oldLevel = oldLevel;
        this.newLevel = newLevel;
    }

    /**
     * 变化后的树等级。
     */
    public int getCurrentLevel() {
        return this.newLevel;
    }

    /**
     * 变化前的树等级。
     */
    public int getOldLevel() {
        return this.oldLevel;
    }

    /**
     * 新等级是否高于旧等级。当前只有升级才会发布本事件，故恒为 {@code true}。
     */
    public boolean isLevelUp() {
        return this.newLevel > this.oldLevel;
    }
}
