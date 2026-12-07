package com.lying.pvz.api.entity.ability;

/**
 * 实体所属阵营。
 *
 * <p><b>实际判定</b>：{@code EntityGroupHander.checkCanTarget(g1, g2)} 用的是
 * {@code (g1.ordinal() - 2) * (g2.ordinal() - 2) < 0}。以 {@link #NEUTRALS}（ordinal 2）
 * 为分界：{@link #OTHER_MONSTERS} / {@link #ZOMBIES} 在左侧，
 * {@link #PLANTS} / {@link #OTHER_GUARDIANS} 在右侧，只有跨阵营才主动互为目标；
 * {@link #NEUTRALS} 不主动选目标，同侧两个阵营也不互相锁定。
 * 近战反击判定 {@code checkCanAttack(g1, g2)} 只要求 {@code g1 != g2}。
 * 玩家的分类值也以 {@code ordinal - 2} 存入 {@code Resources.GROUP_TYPE}。
 *
 * <p><b>持久化警告</b>：本枚举的 {@code ordinal()} 直接写进弹药 / 投射物 NBT
 * 与实体同步数据（如 {@code owner_group}），玩家分组也依赖上面的 ordinal 偏移。
 * <b>新值只能追加在末尾</b>，不能在中间插入或重排。
 */
public enum GroupType {

    /**
     * 除 PVZ 僵尸外的其他怪物。
     */
    OTHER_MONSTERS,

    /**
     * PVZ 僵尸。
     */
    ZOMBIES,

    /**
     * 中立生物。
     */
    NEUTRALS,

    /**
     * 植物。
     */
    PLANTS,

    /**
     * 铁傀儡、雪傀儡、狼等。
     */
    OTHER_GUARDIANS
}