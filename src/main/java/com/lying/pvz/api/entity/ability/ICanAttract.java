package com.lying.pvz.api.entity.ability;

import net.minecraft.world.entity.LivingEntity;

/**
 * 吸引者。实现此接口的实体可以"吸引"其他实体（如防御植物、魅惑菇、饲料灌木）。
 *
 * <p>由 {@code PlantAttractGoal} 每 20 tick 在 {@link #getAttractRange()} 内扫描目标：
 * 先问 {@link #canAttract(LivingEntity)}，再调 {@link #attract(LivingEntity)}。
 * 被吸引方通过 {@link ICanBeAttracted#canBeAttractedBy(ICanAttract)} 决定是否接受，
 * 通过 {@link ICanBeAttracted#attractBy(ICanAttract)} 执行自身的特殊反应
 * （如撑杆跳僵尸丢杆、气球僵尸落地）。
 */
public interface ICanAttract {

    /** 是否能吸引 {@code target}（通常包括视线与对方是否接受吸引）。 */
    boolean canAttract(LivingEntity target);

    /** 执行吸引：普通 Mob 在当前目标不是吸引者时把仇恨设为自身，并回调对方的 {@code attractBy}。 */
    void attract(LivingEntity target);

    /** 吸引范围（方块）。 */
    float getAttractRange();
}