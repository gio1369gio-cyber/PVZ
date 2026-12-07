package com.lying.pvz.common.level.entity.plant.base;

import com.lying.pvz.api.entity.IAlmanacEntry;
import com.lying.pvz.api.entity.projectile.IShooter;
import com.lying.pvz.api.projectile.BulletKind;
import com.lying.pvz.api.projectile.ShotSpec;
import com.lying.pvz.common.level.entity.ai.goal.target.PVZNearestTargetGoal;
import com.lying.pvz.common.level.entity.plant.PlantEntity;
import com.lying.pvz.common.level.entity.plant.appease.StarFruitEntity;
import com.lying.pvz.common.level.entity.plant.spear.CatTailEntity;
import com.lying.pvz.common.projectile.BulletEntity;
import com.lying.pvz.common.projectile.BulletLauncher;
import com.lying.pvz.utils.EntityUtil;
import com.lying.pvz.utils.enums.PAZAlmanacs;
import com.mojang.datafixers.util.Pair;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;

/**
 * 直线射手型植物基类。
 *
 * <p><b>计时模型</b>（两套并存）：
 * <ul>
 *   <li>{@link #SHOOT_TICK}（{@code shootTick}）：发射<b>间隔</b>，由内部
 *       {@link ShooterAttackGoal#tick()} 从 0 递增到 {@link #getShootCD()}；
 *       到达 {@code total - SHOOT_POINT_OFFSET}（动画开始点）时调
 *       {@link #startShootAttack()}。</li>
 *   <li>{@code attackTime}（继承自 {@link PlantEntity}）：单次发射<b>动画</b>，
 *       由 {@link #startShootAttack()} 设定、{@link #normalPlantTick()} 递减；
 *       {@link #canAttackNow()}（{@code attackTime > 0}）为真时才真正
 *       {@link #shootBullet()}。</li>
 * </ul>
 *
 * <p><b>超级模式</b>：{@link ShooterAttackGoal#tick()} 检测到超级时直接
 * {@link #startShootAttack()} 并重置 {@code shootTick}，实现持续连发。
 *
 * <p><b>发射</b>：{@link #performShoot(double, double, double, boolean, double)}
 * 与 {@link #shootByAngle(float, float)} 统一走 {@link BulletKind} 新架构
 * （{@link #getBulletKind()} / {@link #getBulletType()} / {@link #configureShot(ShotSpec)}
 * 经 {@link BulletLauncher#launch(...)}）。
 *
 * <p><b>目标</b>：{@link ShooterNearestTargetGoal} 在 {@link #getShootRange()} ×
 * {@link #getShootHeight()} 内锁定，叠加 {@link #checkY(Entity)} 高度校验；
 * 射程同步写入原版 {@code FOLLOW_RANGE}（见 {@link #initAttributes()}）。
 */
public abstract class PlantShooterEntity extends PlantEntity implements IShooter {
    private static final EntityDataAccessor<Integer> SHOOT_TICK =
            SynchedEntityData.defineId(PlantShooterEntity.class, EntityDataSerializers.INT);

    /**
     * 正前方射击角（度）。
     */
    public static final float FORWARD_SHOOT_ANGLE = 0;
    /**
     * 正后方射击角（度）。
     */
    public static final float BACK_SHOOT_ANGLE = 180;
    /**
     * 左前方射击角（度）。
     */
    public static final float FORWARD_LEFT_SHOOT_ANGLE = -7.5F;
    /**
     * 右前方射击角（度）。
     */
    public static final float FORWARD_RIGHT_SHOOT_ANGLE = 7.5F;
    /**
     * 射击动画时长（tick）。
     */
    public static final int SHOOT_ANIM_CD = 10;
    /**
     * 动画中发出弹药的时间点（tick，自动画开始计）。
     */
    public static final int SHOOT_POINT = SHOOT_ANIM_CD * 3 / 4;
    /**
     * 从发射间隔末尾倒推的动画触发偏移（tick）。
     */
    public static final int SHOOT_POINT_OFFSET = SHOOT_ANIM_CD - SHOOT_POINT;

    public PlantShooterEntity(EntityType<? extends PlantEntity> type, Level worldIn) {
        super(type, worldIn);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SHOOT_TICK, 0);
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        final var followRange = this.getAttribute(Attributes.FOLLOW_RANGE);
        if (followRange != null) {
            followRange.setBaseValue(this.getShootRange());
        }
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(0, new ShooterAttackGoal(this));
        this.addTargetGoals();
    }

    protected void addTargetGoals() {
        this.targetSelector.addGoal(0, new ShooterNearestTargetGoal(
                this, true, false, this.getShootRange(), this.getShootHeight()));
    }

    @Override
    protected void normalPlantTick() {
        super.normalPlantTick();
        if (!this.level().isClientSide() && this.canAttackNow()) {
            this.shootBullet();
        }
        if (this.getAttackTime() > 0) {
            this.setAttackTime(this.getAttackTime() - 1);
        }
    }

    @Override
    public void addAlmanacEntries(List<Pair<IAlmanacEntry, Number>> list) {
        super.addAlmanacEntries(list);
        list.addAll(Arrays.asList(
                Pair.of(PAZAlmanacs.BULLET_DAMAGE, this.getAttackDamage()),
                Pair.of(PAZAlmanacs.SHOOT_CD, this.getShootCD()),
                Pair.of(PAZAlmanacs.SHOOT_RANGE, this.getShootRange())
        ));
    }

    /**
     * 朝当前目标执行一次发射。
     *
     * @param forwardOffset 发射点沿瞄准方向的前向偏移
     * @param rightOffset   发射点沿瞄准方向的右向偏移
     * @param heightOffset  发射点高度偏移（叠加在实体高度 0.7 倍之上）
     * @param needSound     是否播放射击音效
     * @param angleOffset   绕 Y 轴的角度偏移（度）
     */
    public void performShoot(double forwardOffset, double rightOffset, double heightOffset,
                             boolean needSound, double angleOffset) {
        Optional.ofNullable(this.getTarget()).ifPresent(target -> {
            final Vec3 vec = EntityUtil.getNormalisedVector2d(this, target);
            final double deltaY = this.getDimensions(this.getPose()).height() * 0.7F + heightOffset;
            final double deltaX = forwardOffset * vec.x - rightOffset * vec.z;
            final double deltaZ = forwardOffset * vec.z + rightOffset * vec.x;
            final Vec3 pos = new Vec3(
                    this.getX() + deltaX, this.getY() + deltaY, this.getZ() + deltaZ);

            final BulletKind kind = this.getBulletKind();
            if (kind == null || !(this.level() instanceof ServerLevel serverLevel)) {
                return;
            }
            final ShotSpec spec = new ShotSpec();
            this.configureShot(spec);

            Vec3 dir = new Vec3(
                    target.getX() - pos.x,
                    target.getY() + target.getBbHeight() * 0.5 - pos.y,
                    target.getZ() - pos.z);

            // 贴脸：子弹起点已落入目标碰撞盒内时，朝「目标中心」的方向会因水平分量趋近 0
            // 而退化为垂直（子弹朝天飞）。此时改为水平朝目标射击，保证扫掠命中。
            if (target.getBoundingBox().contains(pos)) {
                dir = new Vec3(vec.x, 0.0D, vec.z);
            }
            dir = this.applyAngleOffset(dir.normalize(), angleOffset);

            final BulletEntity bullet = BulletLauncher.launch(serverLevel, this.getBulletType(), this,
                    this.getEntityGroupType(), kind, spec, pos, target, dir);
            if (bullet != null) {
                this.onBulletLaunched(bullet);
            }
            if (needSound) {
                EntityUtil.playSound(this, this.getShootSound());
            }
        });
    }

    /**
     * 按给定水平角（度）发射，不依赖目标。用于三线射手等多向发射。
     *
     * @param angle  水平角（度，0 = 正前方，顺时针）
     * @param height 发射点高度
     */
    public void shootByAngle(float angle, float height) {
        angle *= (float) Math.PI / 180F;
        final double vx = -Mth.sin(angle);
        final double vz = Mth.cos(angle);

        final BulletKind kind = this.getBulletKind();
        if (kind == null || !(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        final ShotSpec spec = new ShotSpec();
        this.configureShot(spec);
        final BulletEntity bullet = BulletLauncher.launch(serverLevel, this.getBulletType(), this,
                this.getEntityGroupType(), kind, spec,
                new Vec3(this.getX(), this.getY() + height, this.getZ()),
                null, new Vec3(vx, 0.0D, vz));
        if (bullet != null) {
            this.onBulletLaunched(bullet);
        }
    }

    /**
     * 绕 Y 轴应用角度偏移（等效旧 shootPea 的 angleOffset）。
     */
    private Vec3 applyAngleOffset(Vec3 dir, double angleOffset) {
        if (angleOffset == 0) {
            return dir;
        }
        final double rad = angleOffset * Math.PI / 180.0;
        final double cos = Math.cos(rad);
        final double sin = Math.sin(rad);
        return new Vec3(dir.x * cos - dir.z * sin, dir.y, dir.x * sin + dir.z * cos);
    }

    /* ================================================================== */
    /* ICanShoot（新架构）                                                  */
    /* ================================================================== */

    /**
     * 新弹药 Kind。返回非 null 时 {@link #performShoot} / {@link #shootByAngle}
     * 走 {@link BulletLauncher} 发射路径。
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
     * 每发配置：变体、伤害覆盖、效果、角度等。
     */
    protected void configureShot(ShotSpec spec) {
    }

    /**
     * 新弹药发射成功后的回调（例如猫尾草缓存制导弹）。
     */
    protected void onBulletLaunched(BulletEntity bullet) {
    }

    @Override
    public float getAttackRange() {
        return this.getShootRange();
    }

    @Override
    public int getAttackInterval() {
        return this.getShootCD();
    }

    protected SoundEvent getShootSound() {
        return SoundEvents.SNOW_GOLEM_SHOOT;
    }

    /**
     * 当前是否处于发射动画中（{@code attackTime > 0}）。
     */
    protected boolean canAttackNow() {
        return this.getAttackTime() > 0;
    }

    /**
     * 单发伤害。子类覆写（通常读技能值）。
     */
    public abstract float getAttackDamage();

    @Override
    public boolean canPAZTarget(Entity entity) {
        return this.checkY(entity) && super.canPAZTarget(entity);
    }

    /**
     * 目标高度校验：目标中心应落于以射手为中心的俯仰锥角（{@link #getMaxShootAngle()}）内，
     * 排除过高 / 过低的目标。
     */
    @Override
    public boolean checkY(Entity target) {
        final double dx = target.getX() - this.getX();
        final double dz = target.getZ() - this.getZ();
        final double minY = target.getY() - this.getY() - this.getEyeHeight();
        final double maxY = minY + target.getBbHeight();
        final double dis = Math.sqrt(dx * dx + dz * dz);
        final double y = dis / this.getMaxShootAngle();
        return minY < y && maxY > -y;
    }

    /**
     * 最大射击俯仰角（度）。用于 {@link #checkY(Entity)} 的高度约束。
     */
    public double getMaxShootAngle() {
        return 60;
    }

    /**
     * 射击射程（方块）。默认 30。
     */
    public float getShootRange() {
        return 30;
    }

    /**
     * 目标检测高度（方块）。默认 2。
     */
    public float getShootHeight() {
        return 2;
    }

    /**
     * 当前是否可射击（默认 {@link #canNormalUpdate()}，即未冻结 / 未黄油 / 未睡眠）。
     */
    public boolean canShoot() {
        return this.canNormalUpdate();
    }

    @Override
    public int getShootCD() {
        return 30;
    }

    @Override
    public float getBulletSpeed() {
        return 1.5F;
    }

    /* ================================================================== */
    /* NBT（ValueInput / ValueOutput）                                      */
    /* ================================================================== */

    @Override
    public void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setShootTick(input.getIntOr("plant_shoot_tick", 0));
    }

    @Override
    public void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("plant_shoot_tick", this.getShootTick());
    }

    public int getShootTick() {
        return this.entityData.get(SHOOT_TICK);
    }

    public void setShootTick(int tick) {
        this.entityData.set(SHOOT_TICK, tick);
    }

    /* ================================================================== */
    /* AI                                                                  */
    /* ================================================================== */

    /**
     * 射手攻击 AI：驱动 {@code shootTick} 间隔计时，在动画开始点触发
     * {@link #startShootAttack()}；超级模式下每 tick 直接触发（持续连发）。
     * 朝向跟随目标（杨桃 {@link StarFruitEntity} 除外）。
     */
    static class ShooterAttackGoal extends Goal {

        protected final PlantShooterEntity shooter;
        protected LivingEntity target;

        public ShooterAttackGoal(PlantShooterEntity shooter) {
            this.shooter = shooter;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (!this.shooter.canShoot()) {
                this.shooter.setShootTick(0);
                return false;
            }
            this.target = this.shooter.getTarget();
            if (!this.checkTarget()) {
                this.target = null;
                this.shooter.setTarget(null);
                return false;
            }
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            return this.canUse();
        }

        @Override
        public void stop() {
            this.shooter.setShootTick(0);
        }

        @Override
        public void tick() {
            if (!(this.shooter instanceof StarFruitEntity)) {
                this.shooter.getLookControl().setLookAt(this.target, 30.0F, 30.0F);
            }
            if (this.shooter.isPlantInSuperMode()) {
                this.shooter.startShootAttack();
                this.shooter.setShootTick(0);
                return;
            }
            final int time = this.shooter.getShootTick();
            final int total = this.shooter.getShootCD();
            if (time >= total) {
                this.shooter.setShootTick(0);
            } else {
                if (time == total - SHOOT_POINT_OFFSET) {
                    this.shooter.startShootAttack();
                }
                this.shooter.setShootTick(time + 1);
            }
        }

        private boolean checkTarget() {
            if (EntityUtil.canAttackEntity(this.shooter, this.target)) {
                if (this.shooter instanceof CatTailEntity) {
                    return EntityUtil.canSeeEntity(this.shooter, this.target);
                }
                return this.shooter.getSensing().hasLineOfSight(this.target);
            }
            return false;
        }
    }

    protected static class ShooterNearestTargetGoal extends PVZNearestTargetGoal {

        private final PlantShooterEntity shooter;

        public ShooterNearestTargetGoal(PlantShooterEntity mobIn, boolean checkSight,
                                        boolean memory, float w, float h) {
            super(mobIn, checkSight, memory, w, h);
            this.shooter = mobIn;
        }

        @Override
        protected boolean checkOther(LivingEntity entity) {
            return super.checkOther(entity) && this.shooter.checkY(entity);
        }
    }
}