package com.lying.pvz.common.level.entity.plant.base;

import com.lying.pvz.api.entity.IAlmanacEntry;
import com.lying.pvz.api.entity.projectile.IPult;
import com.lying.pvz.api.projectile.BulletKind;
import com.lying.pvz.api.projectile.ShotSpec;
import com.lying.pvz.common.init.PvZSoundRegister;
import com.lying.pvz.common.level.entity.ai.goal.attack.PultAttackGoal;
import com.lying.pvz.common.level.entity.ai.goal.target.PVZNearestTargetGoal;
import com.lying.pvz.common.level.entity.plant.PlantEntity;
import com.lying.pvz.common.projectile.BulletEntity;
import com.lying.pvz.common.projectile.BulletLauncher;
import com.lying.pvz.utils.EntityUtil;
import com.lying.pvz.utils.enums.PAZAlmanacs;
import com.mojang.datafixers.util.Pair;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * 投掷型植物基类（卷心菜、西瓜、玉米等）。
 *
 * <p>攻击节奏由 {@link PultAttackGoal} 驱动：每隔 {@link #getPultCD()} 调用
 * {@link #startPultAttack()} 把 {@code attackTime} 置为 {@link #getPultAnimTime()}；
 * {@link #normalPlantTick()} 中 {@code attackTime} 每 tick 递减，在动画中点
 * （{@code attackTime == getPultAnimTime() / 2}）放出弹药。目标由
 * {@link PVZNearestTargetGoal} 在 {@link #getPultRange()} × {@link #getPultHeight()} 内锁定，
 * 射程同步写入原版 {@code FOLLOW_RANGE}（见 {@link #initAttributes()}）。
 *
 * <p><b>弹药</b>：{@link #performPult(LivingEntity)} 统一走 {@link BulletKind} 新架构
 * （{@link #getBulletKind()} 非 null 时经 {@link BulletLauncher} 发射，配合
 * {@link #getBulletType()} / {@link #configureShot(ShotSpec)}）。
 *
 * <p><b>超级模式</b>：进入时 {@link #onSuperStart(boolean)} 重置 {@link #isSuperOut} 并
 * {@link #startPultAttack()}；动画中点若处于超级且未开火，则触发一次范围轰炸
 * {@link #superAttack()}（对 {@link #getSuperRange()} 内所有目标 {@link #doSuperAttackToTarget}），
 * 而非单发。
 *
 * <p><b>目标高度约束</b>：{@link #canPAZTarget(Entity)} 额外校验 {@link #checkY(Entity)}，
 * 保证目标不高于投掷弹道能覆盖的高度。
 */
public abstract class PlantPultEntity extends PlantEntity implements IPult {
    /**
     * 本次超级模式是否已触发过范围轰炸，防止动画中点重复开火。
     */
    protected boolean isSuperOut = false;

    public PlantPultEntity(EntityType<? extends PlantEntity> type, Level worldIn) {
        super(type, worldIn);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(0, new PultAttackGoal(this));
        this.targetSelector.addGoal(0, new PVZNearestTargetGoal(
                this, true, false, this.getPultRange(), this.getPultHeight()));
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        final AttributeInstance followRange = this.getAttribute(Attributes.FOLLOW_RANGE);
        if (followRange != null) {
            followRange.setBaseValue(this.getPultRange());
        }
    }

    @Override
    protected void normalPlantTick() {
        super.normalPlantTick();
        if (!this.level().isClientSide() && this.getAttackTime() > 0) {
            this.setAttackTime(this.getAttackTime() - 1);
            if (this.getAttackTime() == this.getPultAnimTime() / 2) {
                if (this.isPlantInSuperMode() && !this.isSuperOut) {
                    this.isSuperOut = true;
                    this.superAttack();
                } else {
                    this.pultBullet();
                }
            }
        }
    }

    /**
     * 对 {@code target} 执行一次投掷：走 {@link BulletKind} 新架构（配合
     * {@link #getBulletType()} / {@link #configureShot(ShotSpec)}）经
     * {@link BulletLauncher} 发射。发射点固定在实体上方 1.7 格。
     */
    public void performPult(LivingEntity target) {
        Optional.ofNullable(target).ifPresent(t -> {
            final BulletKind kind = this.getBulletKind();
            if (kind == null || !(this.level() instanceof ServerLevel serverLevel)) {
                return;
            }
            final ShotSpec spec = new ShotSpec();
            this.configureShot(spec);
            BulletLauncher.launch(serverLevel, this.getBulletType(), this,
                    this.getEntityGroupType(), kind, spec,
                    new Vec3(this.getX(), this.getY() + 1.7F, this.getZ()), t, null);
            EntityUtil.playSound(this, PvZSoundRegister.PULT_THROW.get());
        });
    }

    /**
     * 超级模式范围轰炸：对 {@link #getSuperRange()} 内所有可攻击目标逐一
     * {@link #doSuperAttackToTarget(LivingEntity)}。
     */
    protected void superAttack() {
        final float range = this.getSuperRange();
        EntityUtil.getTargetableLivings(this, EntityUtil.getEntityAABB(this, range, range))
                .forEach(this::doSuperAttackToTarget);
    }

    @Override
    public void pultBullet() {
        this.performPult(this.getTarget());
    }

    /**
     * 对单个目标执行超级攻击，默认与普通投掷一致（{@link #performPult}）。
     * 子类可覆写以实现特殊超级效果。
     */
    protected void doSuperAttackToTarget(LivingEntity target) {
        this.performPult(target);
    }

    /* ================================================================== */
    /* ICanShoot（新架构）                                                  */
    /* ================================================================== */

    /**
     * 新弹药 Kind；返回非 null 时 {@link #performPult} 走新发射路径。
     */
    @Override
    public @Nullable BulletKind getBulletKind() {
        return null;
    }

    /**
     * 新弹药 EntityType；{@link #getBulletKind()} 非 null 时必须返回非 null。
     */
    protected @Nullable EntityType<? extends BulletEntity> getBulletType() {
        return null;
    }

    /**
     * 每发配置：伤害覆盖、变体、效果等。
     */
    protected void configureShot(ShotSpec spec) {
    }

    @Override
    public float getAttackRange() {
        return this.getPultRange();
    }

    @Override
    public int getAttackInterval() {
        return this.getPultCD();
    }

    public abstract float getSuperDamage();

    @Override
    public boolean shouldPult() {
        return this.canNormalUpdate();
    }

    @Override
    public boolean canPAZTarget(Entity entity) {
        return this.checkY(entity) && super.canPAZTarget(entity);
    }

    /**
     * 高度约束：目标顶部不得高于投掷弹道最高点
     * （{@code 自身 Y + getPultHeight()}）。
     */
    protected boolean checkY(Entity target) {
        return this.getY() + this.getPultHeight() >= target.getY() + target.getBbHeight();
    }

    @Override
    public void startPultAttack() {
        this.setAttackTime(this.getPultAnimTime());
    }

    /**
     * 新架构：覆写 {@link #onSuperStart(boolean)}。
     */
    @Override
    public void onSuperStart(boolean first) {
        super.onSuperStart(first);
        this.isSuperOut = false;
        this.startPultAttack();
    }

    /**
     * 投掷动画时长（tick）。默认 20，弹药在动画中点（{@code animTime / 2}）放出。
     */
    public int getPultAnimTime() {
        return 20;
    }

    @Override
    public void addAlmanacEntries(List<Pair<IAlmanacEntry, Number>> list) {
        super.addAlmanacEntries(list);
        list.addAll(Arrays.asList(
                Pair.of(PAZAlmanacs.BULLET_DAMAGE, this.getAttackDamage()),
                Pair.of(PAZAlmanacs.ATTACK_CD, this.getPultCD()),
                Pair.of(PAZAlmanacs.ATTACK_RANGE, this.getPultRange())
        ));
    }

    /**
     * 单发普通伤害。子类覆写返回具体数值。
     */
    public abstract float getAttackDamage();

    @Override
    public int getPultCD() {
        return 60;
    }

    @Override
    public int getSuperTimeLength() {
        return 60;
    }

    /**
     * 超级模式范围轰炸半径（方块）。默认 15。
     */
    public float getSuperRange() {
        return 15;
    }

    @Override
    public float getPultRange() {
        return 30;
    }

    /**
     * 投掷弹道最高高度（方块）。默认 15，用于目标锁定与 {@link #checkY(Entity)} 高度约束。
     */
    public float getPultHeight() {
        return 15;
    }

    /* ================================================================== */
    /* NBT（ValueInput / ValueOutput）                                      */
    /* ================================================================== */

    @Override
    public void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.isSuperOut = input.getBooleanOr("is_plant_super_out", false);
    }

    @Override
    public void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("is_plant_super_out", this.isSuperOut);
    }
}