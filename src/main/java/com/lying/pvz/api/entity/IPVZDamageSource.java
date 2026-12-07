package com.lying.pvz.api.entity;

/**
 * PVZ 伤害来源标记接口（<b>预留，当前无实现类</b>）。
 *
 * <p>全项目没有任何类实现本接口，也没有以本接口声明的字段 / 参数。
 * 实际使用的伤害来源是 {@code PvZEntityDamageSource}，它直接继承
 * {@code net.minecraft.world.damagesource.DamageSource}；事件处理器与弹药管线一律用
 * {@code instanceof PvZEntityDamageSource} 做伤害上限、状态效果与音效判定。
 *
 * <p>本接口仅为 API 层保留一个可选标记契约：若未来让自定义伤害源实现它，
 * 第三方可用 {@code instanceof IPVZDamageSource} 做归类。当前代码不应依赖该判定。
 */
public interface IPVZDamageSource {
}
