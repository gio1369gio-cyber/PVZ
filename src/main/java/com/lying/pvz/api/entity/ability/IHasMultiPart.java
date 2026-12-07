package com.lying.pvz.api.entity.ability;

/**
 * 多部件碰撞箱能力。
 *
 * <p>僵尸的头 / 手 / 身各自持有独立碰撞箱时实现（如 {@code DefenceZombieEntity}、
 * {@code ZomboniEntity}、{@code BobsleTeamEntityPVZ}）。本接口只暴露生命周期操作，
 * <b>不暴露</b>具体部件实体类型——部件实体是实现层细节，第三方无需直接操作。
 * 实际部件实体是 {@code PVZHealthPartEntity}，其存活还受 {@link #canPartsExist()} 控制。
 *
 * <p>与 {@code IBodyEntity}（掉落肢体的渲染描述）不同：后者是独立实体，
 * 前者是主实体的附属碰撞箱。
 */
public interface IHasMultiPart {

    /** 重建部件（实现中通常先 {@link #removeParts()} 再按当前状态创建）。 */
    void resetParts();

    /** 移除全部部件实体。 */
    void removeParts();

    /** 随本体状态同步部件位置 / 存活（在 tick 或受伤后调用）。 */
    void updateParts();

    /**
     * 当前是否允许部件存在。默认恒 {@code true}；
     * 需要"部件随状态消失"的实体覆写（例如外层防御耗尽后隐藏部件）。
     */
    default boolean canPartsExist() {
        return true;
    }
}