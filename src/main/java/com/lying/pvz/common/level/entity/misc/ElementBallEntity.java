package com.lying.pvz.common.level.entity.misc;

import com.lying.pvz.PvZConfig;
import com.lying.pvz.common.damage.PvZEntityDamageSource;
import com.lying.pvz.common.init.PvZItemRegister;
import com.lying.pvz.common.level.entity.AbstractOwnerEntity;
import com.lying.pvz.common.level.entity.plant.PlantEntity;
import com.lying.pvz.common.level.entity.plant.fire.JalapenoEntity;
import com.lying.pvz.common.level.entity.plant.ice.IceShroomEntity;
import com.lying.pvz.common.level.entity.zombie.PVZZombieEntity;
import com.lying.pvz.common.level.item.card.PlantCardItem;
import com.lying.pvz.utils.EntityUtil;
import com.lying.pvz.utils.PlayerUtil;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 元素球：由玩家发射的冰 / 火抛射物，可直接命中、也可自动追踪。
 * 冰克火、火克冰，命中对应克制植物时不造成伤害；命中僵尸或生物时按最大血量造成伤害。
 */
public class ElementBallEntity extends AbstractOwnerEntity {

	private static final EntityDataAccessor<Integer> ELEMENTS =
			SynchedEntityData.defineId(ElementBallEntity.class, EntityDataSerializers.INT);
	/** 自动追踪时重新搜索目标的间隔（tick，配合随机判定）。 */
	private static final int SEARCH_CD = 20;
	/** 自动追踪时搜索目标的范围（方块）。 */
	private static final float SEARCH_RANGE = 50;

	/** 当前追踪目标（自动球使用）。 */
	protected Entity target;
	/** 是否自动追踪（否则直线飞行）。 */
	protected boolean isAutoBall = false;
	/** 飞行速度。 */
	protected float speed = 0.25F;
	/** 失去 owner 后累计 tick，超过 15 后自毁。 */
	private int removeTick = 0;

	public ElementBallEntity(EntityType<?> entityTypeIn, Level worldIn) {
		super(entityTypeIn, worldIn);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(ELEMENTS, ElementTypes.FLAME.ordinal());
	}

	/**
	 * 清除范围内指定类型的元素球（由克制植物触发）。命中后给发射者对应卡片
	 * 施加冷却惩罚。
	 */
	public static void killElementBalls(LivingEntity attacker, float range, ElementTypes type) {
		attacker.level().getEntitiesOfClass(ElementBallEntity.class,
						EntityUtil.getEntityAABB(attacker, range, range),
						ball -> ball.getElementBallType() == type
								&& EntityUtil.checkCanEntityBeAttack(attacker, ball))
				.forEach(ball -> ball.onKilledByPlants(attacker));
	}

	/**
	 * 被克制植物击杀：给发射者对应克制卡片施加 160 tick 冷却，然后自毁。
	 */
	public void onKilledByPlants(LivingEntity entity) {
		if (entity instanceof PlantEntity plant) {
			plant.getOwnerUUID().ifPresent(uuid -> {
				Player player = this.level().getPlayerByUUID(uuid);
				if (player != null) {
					PlantCardItem item = (this.getElementBallType() == ElementTypes.FLAME
							? PvZItemRegister.ICE_SHROOM_CARD.get()
							: PvZItemRegister.JALAPENO_CARD.get());
					PlayerUtil.setPAZCardCD(player, item.getType(), 160);
				}
			});
		}
		this.discard();
	}

	@Override
	public void tick() {
		this.noPhysics = true;
		super.tick();
		this.tickMove();
		if (!this.level().isClientSide()) {
			this.tickCollision();
			if (this.tickCount >= PvZConfig.LOCAL_CONFIG.EntitySettings.EntityLiveTick.ElementBallLiveTick.get()) {
				this.discard();
				return;
			}
			if (this.isAutoBall) {
				if (EntityUtil.isEntityValid(this.target)) {
					this.setDeltaMovement(this.target.position().subtract(this.position()).normalize().scale(this.speed));
				} else {
					this.findTarget();
				}
			}
			if (this.getOwner() == null) {
				++this.removeTick;
				if (this.removeTick >= 15) {
					this.discard();
				}
			} else {
				this.removeTick = 0;
			}
		}
	}

	/**
	 * 发射：自动球记录追踪目标，直线球按目标方向给初速度；
	 * 无目标时朝 owner 视线方向发射。
	 */
	public void shoot(LivingEntity target) {
		if (target != null) {
			if (this.isAutoBall) {
				this.target = target;
			} else {
				this.setDeltaMovement(target.position().subtract(this.position()).normalize().scale(this.speed));
			}
		} else if (this.getOwner() != null) {
			this.setDeltaMovement(this.getOwner().getLookAngle().normalize().scale(this.speed));
		}
	}

	@Override
	protected void tickMove() {
		if (!this.canSimulateMovement()) {
			return;
		}
		Vec3 motion = this.getDeltaMovement();
		this.setDeltaMovement(motion.scale(this.isAutoBall ? 0.9 : 1));
		this.move(MoverType.SELF, this.getDeltaMovement());
	}

	/**
	 * 自动球重新搜索目标：每 {@link #SEARCH_CD} tick 有概率在
	 * {@link #SEARCH_RANGE} 内选最近可攻击目标。
	 */
	private void findTarget() {
		if (this.random.nextInt(SEARCH_CD) == 0) {
			final List<LivingEntity> list = EntityUtil
					.getTargetableLivings(this, EntityUtil.getEntityAABB(this, SEARCH_RANGE, SEARCH_RANGE))
					.stream().collect(Collectors.toList());
			if (!list.isEmpty()) {
				this.target = list.get(0);
			}
		}
	}

	/**
	 * 碰撞检测：每 10 tick 对周围目标造成伤害——植物/僵尸按最大生命，
	 * 其他生物固定 5 点并击退。冰球克火爆辣椒、火球克冰菇时跳过（不伤害）。
	 */
	private void tickCollision() {
		if (this.level() instanceof ServerLevel serverLevel && this.tickCount % 10 == 0) {
			EntityUtil.getTargetableEntities(this, this.getBoundingBox().inflate(1F)).forEach(target -> {
				if (target instanceof PlantEntity plant) {
					if (target instanceof JalapenoEntity && this.getElementBallType() == ElementTypes.ICE) {
						return;
					}
					if (target instanceof IceShroomEntity && this.getElementBallType() == ElementTypes.FLAME) {
						return;
					}
					target.hurtServer(serverLevel, this.getAttackSource(),
							EntityUtil.getCurrentMaxHealth(plant));
				} else if (target instanceof PVZZombieEntity zombie) {
					target.hurtServer(serverLevel, this.getAttackSource(),
							EntityUtil.getCurrentMaxHealth(zombie));
				} else {
					target.hurtServer(serverLevel, this.getAttackSource(), 5);
					target.setDeltaMovement(target.position().subtract(this.position())
							.normalize().scale(this.speed));
				}
			});
		}
	}

	private PvZEntityDamageSource getAttackSource() {
		if (this.getElementBallType() == ElementTypes.FLAME) {
			return PvZEntityDamageSource.causeFlameDamage(this, this.getOwner());
		}
		return PvZEntityDamageSource.causeIceDamage(this, this.getOwner());
	}

	public void setSpeed(float speed) {
		this.speed = speed;
	}

	public void setAuto(boolean auto) {
		this.isAutoBall = auto;
	}

	@Override
	public EntityDimensions getDimensions(Pose poseIn) {
		return EntityDimensions.scalable(3F, 3F);
	}

	@Override
	public boolean isNoGravity() {
		return true;
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);

		input.getInt("element_ball_type").ifPresent(ord -> {
			ElementTypes[] types = ElementTypes.values();
			if (ord >= 0 && ord < types.length) {
				this.setElementBallType(types[ord]);
			}
		});
		input.getInt("element_target").ifPresent(id -> this.target = this.level().getEntity(id));
		this.speed = input.getFloatOr("element_speed", this.speed);
		this.isAutoBall = input.getBooleanOr("auto_ball", this.isAutoBall);
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);

		output.putInt("element_ball_type", this.getElementBallType().ordinal());
		if (this.target != null) {
			output.putInt("element_target", this.target.getId());
		}
		output.putFloat("element_speed", this.speed);
		output.putBoolean("auto_ball", this.isAutoBall);
	}

	public void setElementBallType(ElementTypes type) {
		this.entityData.set(ELEMENTS, type.ordinal());
	}

	/**
	 * 元素类型（火焰 / 冰）。越界时回退 FLAME，防止存档 / 同步值异常导致崩溃。
	 */
	public ElementTypes getElementBallType() {
		final ElementTypes[] types = ElementTypes.values();
		final int ord = this.entityData.get(ELEMENTS);
		return (ord >= 0 && ord < types.length) ? types[ord] : ElementTypes.FLAME;
	}

	/**
	 * 元素球类型：FLAME（火焰）/ ICE（冰）。
	 */
	public enum ElementTypes {
		FLAME,
		ICE,
	}
}