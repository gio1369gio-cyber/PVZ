package com.lying.pvz.api.entity.projectile;

import com.lying.pvz.api.projectile.BulletKind;
import org.jetbrains.annotations.Nullable;

/**
 * "能发射弹药"的能力。
 *
 * <p>植物（{@link com.lying.pvz.api.entity.plant.IPlantEntity}）与僵尸植物
 * （{@code AbstractZombotanyEntity}）共用本接口。AI goal 通过本接口查询弹药种类与攻击参数，
 * 具体发射统一经 {@code BulletLauncher.launch(...)} 完成。
 *
 * <p>本接口只提供<b>只读参数</b>（弹药种类、射程、间隔），不负责目标选择、冷却计时
 * 与发射动作——那是 AI goal 与实现类的职责。
 *
 * <p>弹药统一走 {@link BulletKind} 新体系：实现类还需自行提供弹药实体类型
 * （{@code PlantShooterEntity#getBulletType()} / {@code PlantPultEntity#getBulletType()}，
 * 均为 protected，不在本接口中）与每发参数（{@code configureShot(ShotSpec)}），
 * 再由 {@code BulletLauncher.launch(...)} 交给 {@code ShotResolver} 绑定来源后生成弹体。
 * 非射手（如部分僵尸植物）让 {@link #getBulletKind()} 返回 {@code null}。
 */
public interface ICanShoot {

    /**
     * 发射的弹药种类。
     *
     * <p>返回 {@code null} 表示该实体不是射手（如继承了僵尸植物公共字段
     * 但不会发射的非射手子类），发射逻辑不应调用它。
     *
     * <p>发射方还需配套 {@code getBulletType()}（弹药实体类型）与
     * {@code configureShot(ShotSpec)}（每发差异），二者是实现基类的 protected 钩子，
     * 并非本接口成员；统一由 {@code BulletLauncher.launch(...)} 消费。
     */
    @Nullable
    BulletKind getBulletKind();

    /**
     * 攻击范围（方块）。AI goal 用于选择目标。
     */
    float getAttackRange();

    /**
     * 攻击间隔（tick）。
     */
    int getAttackInterval();
}