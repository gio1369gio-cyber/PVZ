package com.lying.pvz.api.content.paz;

/**
 * 僵尸类型。
 *
 * <p>当前与 {@link IPlantType} 共用 {@link IPAZType} 的全部元数据字段，
 * 自身不声明额外方法。断肢、攀升等属于运行时能力，见
 * {@code com.lying.pvz.api.entity.ability}（如 {@code ICanClimbWalls}），
 * 不是类型元数据。渲染模型与贴图由客户端 {@code IClientPAZInfo}
 * 按 {@link #getID()} 绑定。
 */
public interface IZombieType extends IPAZType {
}