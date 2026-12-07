package com.lying.pvz.api.content.paz;

/**
 * 植物战斗形态。比 {@link PlantCategory} 细一层，供碰撞 / 目标选择 / 发射行为参考。
 *
 * <p><b>当前实际读取点</b>：{@code PlantEntity#shouldCollideWithEntity(...)} 只读取
 * {@link #MELEE_DEFENSE}——若对方是该形态且 {@code canBeCollidedBy(this)} 为 false，
 * 则直接返回 {@code !EntityUtil.canTargetEntity(this, other)}；返回 true 时走常规碰撞判定。
 * 其余枚举值目前是类型元数据与文档标签，没有被基类逻辑分支消费；
 * 射击 / 投掷行为实际由 {@code ICanShoot#getBulletKind()} 决定。
 *
 * <p>旧版 {@code shouldCollideWithEntity} 中
 * {@code instanceof SquashEntity / SpikeWeedEntity} 的硬编码判定已由上述机制替代。
 *
 * <p>本枚举的 {@code ordinal()} <b>不</b>被持久化——它只是编译期元数据。
 */
public enum PlantCombatStyle {

    /**
     * 近战攻击型：大嘴花、窝瓜。接触 / 咬合触发伤害。
     */
    MELEE_ATTACK,

    /**
     * 近战防御型：地刺、地刺王。被踩时反伤，占格阻挡。
     */
    MELEE_DEFENSE,

    /**
     * 远程平射：豌豆射手、机枪射手。直线弹道。
     */
    RANGED_DIRECT,

    /**
     * 远程抛物线：卷心菜投手、西瓜投手、玉米加农炮。
     */
    RANGED_LOB,

    /**
     * 主动防御：坚果墙、高坚果、南瓜壳。无攻击，纯血量。
     */
    DEFENSE_ACTIVE,

    /**
     * 无战斗形态：向日葵、咖啡豆、三叶草等特殊植物。
     */
    NONE
}