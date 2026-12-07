package com.lying.pvz.api.entity.ability;

import net.minecraft.world.entity.LivingEntity;

/**
 * 可被收集的实体（阳光、金币、资源掉落物等）。
 *
 * <p>两条调用路径：{@code DropEntity#playerTouch(...)} 在玩家触碰时收集；
 * {@code ResourceCollectorItem} 在右键 / 范围收取时筛选 {@link #canCollectBy(LivingEntity)}
 * 通过的实体并调用 {@link #onCollect(LivingEntity)}。
 */
public interface ICollectible {

    /** 该实体当前能否被指定生物收集。 */
    boolean canCollectBy(LivingEntity living);

    /** 执行收集（加资源、播放音效、移除自身等由实现决定）。 */
    void onCollect(LivingEntity living);
}