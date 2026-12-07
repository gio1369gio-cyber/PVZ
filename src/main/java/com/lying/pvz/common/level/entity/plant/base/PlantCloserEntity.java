package com.lying.pvz.common.level.entity.plant.base;

import com.lying.pvz.common.damage.PvZEntityDamageSource;
import com.lying.pvz.common.level.entity.ai.goal.target.PVZNearestTargetGoal;
import com.lying.pvz.common.level.entity.plant.PlantEntity;
import com.lying.pvz.utils.EntityUtil;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

import javax.annotation.Nonnull;

/**
 * 近战 / 靠近攻击类植物基类。
 *
 * <p>通过 {@link PVZNearestTargetGoal} 在 {@link #closeWidth} × {@link #closeHeight}
 * 范围内锁定最近的可攻击目标；{@link #normalPlantTick()} 中目标有效时
 * {@link #focusOnTarget(LivingEntity)} 转向目标，攻击计时（{@link #getAttackTime()}）
 * 达到 {@link #getAttackCD()} 时触发 {@link #performAttack(LivingEntity)}，
 * 目标丢失则清零计时。
 *
 * <p>超级模式持续 20 tick（见 {@link #getSuperTimeLength()}）。
 */
public abstract class PlantCloserEntity extends PlantEntity {

    /**
     * 目标检测宽度（XZ 范围）。
     */
    protected float closeWidth = 1.5F;
    /**
     * 目标检测高度（Y 范围）。
     */
    protected float closeHeight = 1.5F;

    public PlantCloserEntity(EntityType<? extends PlantEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.targetSelector.addGoal(0, new PVZNearestTargetGoal(
                this, true, false, this.getCloseWidth(), this.getCloseHeight()));
    }

    @Override
    protected void normalPlantTick() {
        super.normalPlantTick();
        if (!this.level().isClientSide() && this.canCheckDistance()) {
            if (EntityUtil.isEntityValid(this.getTarget())) {
                this.focusOnTarget(this.getTarget());
                final int time = this.getAttackTime();
                if (time >= this.getAttackCD()) {
                    this.performAttack(this.getTarget());
                }
                this.setAttackTime(time + 1);
            } else {
                this.setAttackTime(0);
            }
        }
    }

    /**
     * 让植物看向目标。默认用 {@link net.minecraft.world.entity.ai.control.LookControl}
     * 以 30° 角速度转向；子类可覆写以实现自定义朝向（如无需转向的喷菇）。
     */
    public void focusOnTarget(@Nonnull LivingEntity target) {
        this.getLookControl().setLookAt(target, 30F, 30F);
    }

    /**
     * 是否执行攻击距离 / 目标校验。默认 {@code true}；子类可覆写返回 {@code false}
     * 以跳过 {@link #normalPlantTick()} 中的攻击逻辑。
     */
    public boolean canCheckDistance() {
        return true;
    }

    /**
     * 执行一次攻击动作。由 {@link #normalPlantTick()} 在攻击计时达到
     * {@link #getAttackCD()} 时调用。
     */
    public abstract void performAttack(LivingEntity target);

    /**
     * 植物免疫判断的覆写：除基础超级免疫外，当攻击来源是「可被本植物视为目标」的实体时，
     * 额外免疫强制伤害（{@link PvZEntityDamageSource#isEnforceDamage(DamageSource)}）。
     */
    @Override
    public boolean isPlantImmuneTo(DamageSource source) {
        if (this.canBeImmuneToEnforce(source.getEntity())) {
            return super.isPlantImmuneTo(source) || PvZEntityDamageSource.isEnforceDamage(source);
        }
        return super.isPlantImmuneTo(source);
    }

    /**
     * 攻击来源实体是否满足「本植物可对其免疫强制伤害」的判定。
     * 默认委托 {@link #checkCanPAZTarget(Entity)}。
     */
    protected boolean canBeImmuneToEnforce(Entity entity) {
        return this.checkCanPAZTarget(entity);
    }

    @Override
    public int getSuperTimeLength() {
        return 20;
    }

    /**
     * 攻击冷却（tick）。默认 10，子类覆写调整攻击频率。
     */
    public int getAttackCD() {
        return 10;
    }

    /**
     * 目标检测宽度（XZ 范围）。默认 1.5。
     */
    public float getCloseWidth() {
        return 1.5F;
    }

    /**
     * 目标检测高度（Y 范围）。默认 1.5。
     */
    public float getCloseHeight() {
        return 1.5F;
    }
}
