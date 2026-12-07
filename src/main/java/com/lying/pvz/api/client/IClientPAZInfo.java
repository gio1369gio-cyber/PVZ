package com.lying.pvz.api.client;

import net.minecraft.resources.Identifier;

/**
 * 客户端渲染元数据（纯数据，不含客户端类型）。
 *
 * <p><b>加载约束</b>：本接口<b>不 import 任何 {@code net.minecraft.client.*} 类型</b>，
 * 可以安全出现在公共 API 包中。实例由客户端 {@code ClientModelRegistry} 在注册
 * 植物 / 僵尸时创建（{@code ClientPAZInfo} 记录），通过 {@link IClientLookup}
 * 按 {@link Identifier} 查询；模型工厂本身不经过本接口。
 */
public interface IClientPAZInfo {

    /**
     * 渲染缩放倍率。
     *
     * <p>由 {@code ClientModelRegistry.registerPlant/registerZombie(id, scale, ...)}
     * 注册；renderer 用它缩放 PoseStack（迷你僵尸还会再乘一个系数）。
     */
    float getRenderScale();

    /**
     * 本体纹理的完整资源标识符。
     *
     * <p>当前注册值为 {@code <namespace>:textures/entity/...png}（见
     * {@code PVZModelRegistrations.texture(...)}），不是相对
     * {@code assets/<namespace>/textures/} 的路径。renderer 会用它调用
     * {@code getZombieModel().renderType(texture)} 得到 {@code RenderType}。
     */
    Identifier getTexture();
}