package com.lying.pvz.api.entity.ability;

/**
 * 有超级模式的植物。由 {@code PlantEntity} 实现。
 *
 * <p>超级模式 = 短时间内强化（攻击翻倍、范围扩大、自动反击等），
 * 由具体植物在 {@link #onSuperStart(boolean)} 里实现效果。
 * 入口统一走 {@code PlantEntity#makeSuper()}：有外层且未超级化时只强化外层，
 * 否则才让本植物进入超级模式。
 *
 * <p>接口本身没有 {@link #getSuperTimeLength()} 的默认实现；
 * {@code PlantEntity} 默认返回 0 表示不能启动，有 super 的子类覆写为正数。
 * {@link #canStartSuperMode()} 的默认实现只检查时长；
 * {@code PlantEntity} 还叠加了"能正常更新且当前不在超级模式"的条件。
 */
public interface ICanSuperMode {

    /** 超级模式持续时间（tick），必须 {@code > 0} 才可启动。 */
    int getSuperTimeLength();

    /**
     * 进入超级模式时回调。
     *
     * @param first 是否首次进入（首次会触发玩家成就；外层联动时传 false 避免递归）
     */
    void onSuperStart(boolean first);

    /** 当前是否可启动超级模式（默认仅检查持续时间）。 */
    default boolean canStartSuperMode() {
        return this.getSuperTimeLength() > 0;
    }
}