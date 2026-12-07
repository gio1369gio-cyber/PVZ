package com.lying.pvz.api.client;

import net.minecraft.resources.Identifier;

import java.util.Optional;

/**
 * 客户端渲染元数据的只读查询视图。
 *
 * <p><b>加载约束</b>：本接口本身<b>不 import 任何 {@code net.minecraft.client.*} 类型</b>，
 * 可以安全放在公共 API 包中，不会在服务端加载时触发客户端类解析。
 * 实现由客户端侧注入（{@code PVZAPI.bootstrapClient(...)}，当前实现为
 * {@code PVZClientLookupImpl}），因此只有客户端会填充该引用。
 *
 * <p><b>可用性</b>：必须通过 {@code PVZAPI.client()} 获取；若尚未 bootstrap
 * （例如专用服务端环境或过早访问），该方法会抛 {@link NullPointerException}。
 *
 * @see IClientPAZInfo
 */
public interface IClientLookup {

    /**
     * 按 PAZ 类型 ID 查询渲染元数据。
     *
     * <p>当前实现直接委托 {@code ClientModelRegistry.getInfo(id)}；ID 未注册时返回
     * {@link Optional#empty()}，调用方（renderer）需自行兜底纹理与缩放。
     *
     * @param id 植物 / 僵尸 / 使用同一套元数据的投射物的类型 ID
     * @return 对应的纹理与渲染缩放；未注册为空
     */
    Optional<IClientPAZInfo> paz(Identifier id);
}