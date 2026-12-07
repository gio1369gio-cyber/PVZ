package com.lying.pvz.api.entity.projectile;

import com.lying.pvz.api.entity.IPAZEntity;
import com.lying.pvz.api.entity.ability.GroupType;
import com.lying.pvz.api.entity.ability.IHasOwner;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

/**
 * 弹药对外的<b>最小契约</b>。
 *
 * <p>API 层只暴露"能快照发射者、能瞄准、能读阵营 / 生命周期"；具体飞行 / 命中 /
 * 穿透 / 变体由实现类承担。
 *
 * <p><b>适用范围</b>：本接口服务于仍以实体形式存在的老弹药——保龄球、标记箭
 * （{@code TargetArrowEntity}）、僵尸导弹（{@code ZombotMissileEntity}）等，
 * 由 {@code AbstractPAZProjectile} / {@code TargetArrowEntity} 实现。
 * 植物 / 僵尸植物的常规弹药现统一走 {@link com.lying.pvz.api.projectile.BulletKind}
 * 体系（{@code BulletEntity implements IBullet}），<b>不</b>实现本接口；
 * 发射方见 {@code ICanShoot#getBulletKind()}。
 *
 * <p>{@link #shootFrom(IPAZEntity)} 应在加入世界前调用一次以快照发射者数据；
 * 之后飞行中不再回头读发射者（此为实现约定，非接口强制）。
 */
public interface IPAZProjectile extends IHasOwner {

    /**
     * 从发射者快照参数。
     *
     * <p>{@code AbstractPAZProjectile} 的实现快照：阵营（{@code getEntityGroupType()}）、
     * {@code PROJECTILE} 面技能、植物卡片附魔（仅当发射者是植物）、owner UUID、
     * 发射原点、穿透次数、弹速与基础伤害，并在末尾回调 {@code onShootFrom(shooter)}
     * 供子类追加初始化（如变体、生命周期覆盖）。
     * {@code TargetArrowEntity} 的实现较简单，只快照阵营与 owner。
     *
     * <p>应在加入世界之前调用一次；之后飞行中不再回头读发射者。
     */
    void shootFrom(IPAZEntity shooter);

    /**
     * 朝目标瞄准（按轨迹类型决定直线或弹道）。
     */
    void aimAt(LivingEntity target);

    /**
     * 朝方向瞄准。
     */
    void aimAt(Vec3 direction);

    /**
     * 发射时快照的阵营。僵尸植物发射的弹药为 {@link GroupType#ZOMBIES}。
     */
    GroupType getOwnerGroup();

    /**
     * 存活时间上限（tick 数）。弹药在 {@code tickCount >= getMaxLiveTick()} 时销毁
     * （见 {@code AbstractPAZProjectile#tick()}），因此这是<b>上限</b>而非"剩余 tick"；
     * 发射者 / 子类可覆写默认值。
     */
    int getMaxLiveTick();

    /**
     * 设置存活时间上限（tick 数）。发射者可通过 {@code onShootFrom} 覆盖默认值。
     */
    void setMaxLiveTick(int ticks);

    /**
     * 解析拥有者实体。无主或拥有者不在世界中时返回空。
     *
     * <p>默认基于 {@link IHasOwner#getOwnerUUID()} 在 {@code level} 中查找。
     *
     * <p><b>注意</b>：不能用 {@code flatMap}——{@code Level.getEntity(UUID)}
     * 返回可空的 {@code Entity}，而非 {@code Optional<Entity>}。用
     * {@code map} 即可，它会在 mapper 返回 {@code null} 时自动转为
     * {@link Optional#empty()}。
     *
     * <p>实现可覆写为缓存命中，避免每次查找实体索引。
     */
    default Optional<Entity> getOwnerEntity(Level level) {
        return this.getOwnerUUID().map(level::getEntity);
    }
}