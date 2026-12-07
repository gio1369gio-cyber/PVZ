package com.lying.pvz.common.level.entity.zombie.base;

import com.lying.pvz.common.damage.PvZEntityDamageSource;
import com.lying.pvz.common.init.PvZSoundRegister;
import com.lying.pvz.common.level.entity.zombie.PVZZombieEntity;
import com.lying.pvz.utils.EntityUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

/**
 * 载具僵尸基类（雪橇车、投石车等）。
 *
 * <p>特点：
 * <ul>
 *   <li><b>整身不掉部件</b>：构造时 {@link #setIsWholeBody()}，无断肢掉落；</li>
 *   <li><b>免疫冰冻/迷你</b>：载具不可被冻结、不可迷你化；</li>
 *   <li><b>碾压伤害</b>：攻击伤害源为 {@code causeCrushDamage}，对生物造成其
 *       最大生命 100% 的碾压伤害（{@link #getModifyAttackDamage}）；</li>
 *   <li><b>血低冒烟</b>：血量 ≤ 1/4 时 {@link #isCarShaking()} 为真，客户端每 tick
 *       冒烟；</li>
 *   <li><b>死亡爆炸</b>：{@link #onRemoveWhenDeath()} 播放爆炸音效 / 生成爆炸粒子，
 *       死亡动画仅 {@link #getDeathTime()} 2 tick（快速移除）。</li>
 * </ul>
 *
 * <p>不破坏植物方块（{@link #canBreakPlantBlock()} 返回 false），抗性击退
 * （{@link #getKBValue()} 返回 1）。
 */
public abstract class CarZombieEntity extends PVZZombieEntity {

	public CarZombieEntity(EntityType<? extends PVZZombieEntity> type, Level worldIn) {
		super(type, worldIn);
		this.setIsWholeBody();
		this.canBeFrozen = false;
		this.canBeMini = false;
	}

	@Override
	public void zombieTick() {
		super.zombieTick();
		if (this.level().isClientSide() && this.isCarShaking()) {
			for (int i = 1; i <= 3; i++) {
				this.level().addParticle(ParticleTypes.SMOKE,
						this.getX(), this.getY(), this.getZ(),
						(this.getRandom().nextFloat() - 0.5) / 10, 0.05,
						(this.getRandom().nextFloat() - 0.5) / 10);
			}
		}
	}

	@Override
	protected void onRemoveWhenDeath() {
		if (!this.level().isClientSide()) {
			EntityUtil.playSound(this, PvZSoundRegister.CAR_EXPLOSION.get());
		} else {
			for (int i = 0; i < 4; ++i) {
				this.level().addParticle(ParticleTypes.EXPLOSION,
						this.getX(), this.getY(), this.getZ(), 0, 0, 0);
			}
		}
		super.onRemoveWhenDeath();
	}

	@Override
	public float getKBValue() {
		return 1;
	}

	/**
	 * 载具是否在冒烟（血量 ≤ 最大生命 1/4）。
	 */
	public boolean isCarShaking() {
		return this.getHealth() <= this.getMaxHealth() / 4;
	}

	@Override
	public boolean canBreakPlantBlock() {
		return false;
	}

	@Override
	protected PvZEntityDamageSource getZombieAttackDamageSource() {
		return PvZEntityDamageSource.causeCrushDamage(this);
	}

	/**
	 * 碾压伤害：对生物造成其最大生命 100% 的伤害（即直接碾压致死）。
	 */
	@Override
	protected float getModifyAttackDamage(Entity entity, float f) {
		if (entity instanceof LivingEntity living) {
			return EntityUtil.getMaxHealthDamage(living, 1.0F);
		}
		return f;
	}

	@Override
	protected int getDeathTime() {
		return 2;
	}
}