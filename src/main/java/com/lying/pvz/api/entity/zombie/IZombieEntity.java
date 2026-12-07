package com.lying.pvz.api.entity.zombie;

import com.lying.pvz.api.entity.IPAZEntity;

/**
 * 僵尸实体标记契约（空接口）。
 *
 * <p>当前唯一实现为 {@code PVZZombieEntity}。僵尸与植物共用的数据 / 状态走
 * {@link IPAZEntity}；断手、断头、攀升、迷你化等僵尸专属行为由
 * {@code com.lying.pvz.api.entity.ability} 下的能力接口表达
 * （{@code ICanDropBodyParts}、{@code ICanClimbWalls}、{@code ICanBeMini} 等）。
 * 本接口不声明方法，仅用于类型标记。
 *
 * <p><b>实际调用方</b>：{@code LivingEventHandler#handleHurtDamage} 用
 * {@code instanceof IZombieEntity} 识别僵尸互伤，并把僵尸来源对僵尸目标的伤害限制在
 * 100 以内（Boss 打非 Boss 不受该限制，Boss 另有独立上限）。
 */
public interface IZombieEntity extends IPAZEntity {
}
