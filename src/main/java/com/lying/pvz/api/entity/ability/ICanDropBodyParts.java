package com.lying.pvz.api.entity.ability;

import net.minecraft.world.damagesource.DamageSource;

/**
 * 会掉落身体部件的僵尸（掉手、掉头）。由 {@code PVZZombieEntity} 实现。
 *
 * <p>实际触发点在 {@code PVZZombieEntity#hurtServer(...)}：配置项
 * {@code ConfigUtil.enableZombieDropParts()} 开启后，受伤时按血量阈值
 * （掉头：生命 &lt; 10 且低于最大生命 10%）调用
 * {@link #onLostPart(BodyType, DamageSource)}。本接口本身不提供默认实现，
 * 子类可覆写 {@link #canLostHand()} / {@link #canLostHead()} 或掉落后效果。
 */
public interface ICanDropBodyParts {

    /**
     * 该僵尸类型<b>是否具备</b>掉手能力（类型/配置位，非当前状态）。
     */
    boolean canLostHand();

    /** 该僵尸类型是否具备掉头能力。 */
    boolean canLostHead();

    /** 当前是否已经掉手（{@code PAZState.LOST_HAND}）。 */
    boolean hasLostHand();

    /** 当前是否已经掉头（{@code PAZState.LOST_HEAD}）。 */
    boolean hasLostHead();

    /**
     * 掉部件的统一入口：实现层置状态位并生成 {@code ZombieDropBodyEntity}；
     * 死亡时 {@link BodyType#BODY} 的掉落寿命为 40 tick。
     *
     * @param type   掉的部件
     * @param source 致伤来源
     */
    void onLostPart(BodyType type, DamageSource source);
}