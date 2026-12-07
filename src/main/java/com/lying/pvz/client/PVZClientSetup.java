package com.lying.pvz.client;

import com.lying.pvz.api.PVZAPI;
import com.lying.pvz.client.impl.PVZClientLookupImpl;
import com.lying.pvz.client.registry.PVZModelRegistrations;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * 客户端事件注册入口。
 *
 * <p>{@link #register(IEventBus)} 在客户端 mod 构造时挂载
 * {@link FMLClientSetupEvent} 监听；事件触发时依次：
 * <ol>
 *   <li>填充模型 / 贴图 / 缩放注册表（{@code PVZModelRegistrations}）；</li>
 *   <li>注入客户端查询视图（{@code PVZClientLookupImpl}）。</li>
 * </ol>
 */
public final class PVZClientSetup {

    private PVZClientSetup() {
    }

    public static void register(IEventBus modBus) {
        modBus.addListener(PVZClientSetup::onClientSetup);
    }

    /* ------------------------------------------------------------------ */
    /* FMLClientSetupEvent                                                 */
    /* ------------------------------------------------------------------ */

    private static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            // 1) 填充模型 / 贴图 / 缩放注册表
            PVZModelRegistrations.registerAll();
            // 2) 注入客户端查询视图
            PVZAPI.bootstrapClient(new PVZClientLookupImpl());
        });
    }


}