package com.lying.pvz.api.entity.projectile;

/**
 * 投掷型行为契约。
 *
 * <p>继承 {@link ICanShoot}：对外查询统一走 {@code getBulletKind} /
 * {@code getAttackRange} / {@code getAttackInterval}；本接口额外暴露
 * 动画节奏（{@link #getPultCD} / {@link #startPultAttack}）、射程（{@link #getPultRange}）
 * 与发射入口（{@link #pultBullet}），供投手 AI goal 驱动。
 *
 * <p>实现基类为 {@code PlantPultEntity}（投手植物）与 {@code CatapultZombieEntity}（投石车僵尸）：
 * 前者 {@code getAttackInterval()} 委托 {@link #getPultCD()}、{@code getAttackRange()}
 * 委托 {@link #getPultRange()}；动画中点触发 {@link #pultBullet()}，
 * 超级模式下另有一次范围轰炸（由实现类处理，不在本接口）。
 */
public interface IPult extends ICanShoot {

	/**
	 * 当前是否应当投掷。{@code PlantPultEntity} 实现为 {@code canNormalUpdate()}；
	 * AI goal 在起手前检查。
	 */
	boolean shouldPult();

	/**
	 * 投掷冷却（tick）。{@link ICanShoot#getAttackInterval()} 在植物实现中即返回本值。
	 */
	int getPultCD();

	/**
	 * 播放投掷动画并把动画计时器置为 {@code getPultAnimTime()}；
	 * 计时递减到中点时由实现调用 {@link #pultBullet()}。
	 */
	void startPultAttack();

	/**
	 * 投掷射程（方块）。用于目标选择，并同步到原版 FOLLOW_RANGE 属性。
	 */
	float getPultRange();

	/**
	 * 投掷弹药（完成瞄准与发射）。实现取 {@code getBulletKind()} 与
	 * {@code getBulletType()}，填 {@code ShotSpec} 后经 {@code BulletLauncher.launch(...)} 发射。
	 */
	void pultBullet();
}