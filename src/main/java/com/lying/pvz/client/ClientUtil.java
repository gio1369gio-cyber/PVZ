package com.lying.pvz.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.player.Player;

/**
 * 客户端常用单例的便捷访问器：Minecraft 实例、本地玩家、字体、客户端世界。
 *
 * <p>仅在物理客户端侧调用；这些方法不做空值保护，调用方需保证在游戏已启动
 * （非标题屏、非加载中）时使用。
 */
public class ClientUtil {

    public static Minecraft getMinecraft() {
        return Minecraft.getInstance();
    }

    public static Player getClientPlayer() {
        return Minecraft.getInstance().player;
    }

    public static Font getFont() {
        return Minecraft.getInstance().font;
    }

    public static ClientLevel getClientLevel() {
        return Minecraft.getInstance().level;
    }
}
