package com.lying.pvz.api.entity.projectile;

import net.minecraft.world.entity.Entity;

/**
 * 直线射手行为契约。
 *
 * <p>继承 {@link ICanShoot}：跨模组查询统一走 {@code getBulletKind} /
 * {@code getAttackRange} / {@code getAttackInterval}；本接口额外暴露
 * 动画节奏（{@link #getShootCD} / {@link #startShootAttack}）、发射入口
 * （{@link #shootBullet}）与朝向校验（{@link #checkY}），
 * 供直线射手 AI goal 在 tick 中驱动。
 *
 * <p>实现基类为 {@code PlantShooterEntity}：其中 {@code getAttackInterval()}
 * 委托 {@link #getShootCD()}，{@code getAttackRange()} 委托射程字段。
 */
public interface IShooter extends ICanShoot {

	/**
	 * 立即发射一发弹药。实现取 {@code getBulletKind()} 与 {@code getBulletType()}，
	 * 填 {@code ShotSpec} 后经 {@code BulletLauncher.launch(...)} 发射。
	 */
	void shootBullet();

	/**
	 * 发射冷却（tick）。植物实现中 {@link ICanShoot#getAttackInterval()} 即返回本值。
	 */
	int getShootCD();

	/**
	 * 弹药初速度（方块 / tick）。
	 *
	 * <p><b>注意</b>：当前常规弹药的弹速由 {@code ShotSpec.speed(...)} /
	 * {@code BulletKind.motion()} 决定，射手侧本方法已无调用方；
	 * 弹体自身另有同名方法（{@code AbstractPAZProjectile#getBulletSpeed()}）用于设置速度。
	 */
	float getBulletSpeed();

	/**
	 * 播放发射前动画。
	 */
	void startShootAttack();

	/**
	 * 目标 Y 轴校验（同行判定）。用于直线射手排除不同高度的目标。
	 */
	boolean checkY(Entity target);
}