package com.lying.pvz.api.entity.ability;

import net.minecraft.world.entity.Entity;

/**
 * 自定义"能不能被其他植物碰到"的规则。
 *
 * <p>与近战防御型植物配合：{@code PlantEntity#shouldCollideWithEntity(...)} 先检查
 * 对方植物的战斗形态是否为 {@code PlantCombatStyle#MELEE_DEFENSE}，
 * 再调用本方法。若返回 false，基类直接返回
 * {@code !EntityUtil.canTargetEntity(this, other)} 的结果；返回 true 时沿用常规碰撞判定。
 *
 * <p>本接口<b>没有</b>默认方法；{@code PlantEntity} 基类返回 {@code true}，
 * 特殊植物可覆写以排除某些实体。
 */
public interface ICanBeCollidedBy {

    /**
     * 本实体是否与 {@code other} 发生碰撞。
     *
     * @param other 可能与自己碰撞的实体
     * @return true 表示允许碰撞
     */
    boolean canBeCollidedBy(Entity other);
}