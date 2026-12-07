package com.lying.pvz.api.entity.ability;

/**
 * 可被迷你化的僵尸。由 {@code PVZZombieEntity} 实现。
 *
 * <p>迷你化时生命上限按 {@link #getMiniLifeRatio()} 缩放，并附加永久速度 / 力量效果；
 * 具体由 {@link #onBeMini()} 实现（防御僵尸还会同步缩放外层部件）。
 * 是否允许迷你由 {@code IPAZEntity#canBeMini()} 决定：{@code AbstractPAZEntity}
 * 的字段默认为 {@code true}，不需要的实体可置为 {@code false}。
 */
public interface ICanBeMini {

    /** 迷你化时生命倍率，默认 0.6（按本体 {@code getLife()} 计算）。 */
    default float getMiniLifeRatio() {
        return 0.6F;
    }

    /** 迷你化时附加的效果，由实现类决定加什么药水效果。 */
    void onBeMini();
}