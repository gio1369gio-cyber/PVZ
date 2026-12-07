package com.lying.pvz.api.entity.ability;

/**
 * 身体部位。用于 {@link ICanDropBodyParts} 的肢体掉落与
 * {@code ZombieDropBodyEntity} / 渲染模型选择对应 ModelPart。
 *
 * <p><b>持久化警告</b>：{@code ZombieDropBodyEntity} 把 {@code ordinal()} 写进
 * 同步数据与 NBT（{@code body_part_type}），读取时越界回退到 {@link #HAND}。
 * <b>新值只能追加在末尾</b>，不能在中间插入或重排。
 */
public enum BodyType {

    /** 手（掉落肢体的默认/旧值）。 */
    HAND,
    /** 头。 */
    HEAD,
    /** 整具身体（僵尸死亡时掉落）。 */
    BODY,
    /** 左手；用于多部件碰撞箱。 */
    LEFT_HAND,
    /** 右手；用于多部件碰撞箱。 */
    RIGHT_HAND,
    /** 左腿；用于多部件碰撞箱。 */
    LEFT_LEG,
    /** 右腿；用于多部件碰撞箱。 */
    RIGHT_LEG
}