package com.lying.pvz.api.entity.ability;

/**
 * 能攀墙的僵尸。由 {@code PVZZombieEntity} 实现。
 *
 * <p>{@code normalZombieTick()} 在 {@link #isClimbing()} 为真时，
 * 于 {@code maxClimbUpTick} 之内把竖直速度设为 {@link #getClimbSpeed()}，
 * 即撞墙后短暂上浮而非无限爬升。基类用 {@code horizontalCollision} 判定；
 * 气球僵尸、空降僵尸等覆写 {@link #isClimbing()} 增加额外条件。
 */
public interface ICanClimbWalls {

    /** 当前是否正在攀墙（基类：是否存在水平碰撞）。 */
    boolean isClimbing();

    /** 攀墙时向上的速度分量，基类实现为 0.3。 */
    double getClimbSpeed();
}