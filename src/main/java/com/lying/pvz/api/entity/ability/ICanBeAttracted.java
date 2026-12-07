package com.lying.pvz.api.entity.ability;

/**
 * 可被吸引。由 {@code IPAZEntity} 继承，实际实现主要是僵尸
 * （{@code PVZZombieEntity} 及撑杆跳 / 气球 / 蹦极等变体），
 * 被 {@code ICanAttract} 植物（防御植物、魅惑菇、饲料灌木）选中时使用。
 *
 * <p>僵尸子类可覆写两个方法表达"不接受吸引"或"被吸引时先脱掉特殊装备"。
 */
public interface ICanBeAttracted {

    /** 是否能被指定吸引者吸引；返回 false 时植物侧不会执行吸引。 */
    boolean canBeAttractedBy(ICanAttract defender);

    /**
     * 执行被吸引。
     *
     * <p>{@code PVZZombieEntity} 的默认实现为空；僵尸变体用它先脱掉特殊装备
     * （撑杆、气球等）。普通 Mob 的仇恨由吸引方的
     * {@code ICanAttract#attract(LivingEntity)} 设置。
     */
    void attractBy(ICanAttract defender);
}