package com.lying.pvz.api.client.model;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

/**
 * 植物模型接口。
 *
 * <p><b>加载约束</b>：本接口 import 客户端专用类型，<b>禁止服务端引用</b>。
 * 由客户端 {@code ClientModelRegistry} 按 {@code IPlantType.getID()} 持有工厂
 * （工厂接收 {@code ModelPart}，返回本接口实例）。
 *
 * <p><b>1.21 渲染系统</b>：{@code EntityModel<T>} 的 {@code T} 是
 * {@link EntityRenderState} 的子类（渲染状态），不再是实体类型；
 * 本接口用通配符返回，避免绑定具体的渲染状态实现。
 */
public interface IPlantModel {

    /**
     * 返回用于本体渲染的模型，例如 {@code PvZPlantModel}。
     */
    EntityModel<? extends EntityRenderState> getPlantModel();
}