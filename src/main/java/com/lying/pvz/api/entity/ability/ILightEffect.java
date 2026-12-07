package com.lying.pvz.api.entity.ability;

import net.minecraft.world.effect.MobEffectInstance;

/**
 * 光源类状态效果提供者。当前由 {@code PlanternEntity}（灯笼草）实现。
 *
 * <p>灯笼草周期性地把 {@link #getLightEyeEffect()} 加到范围内实体上，
 * 用于照亮 / 标记等效果；返回的是可直接传给 {@code LivingEntity#addEffect(...)}
 * 的效果实例。
 */
public interface ILightEffect {

    /** 灯笼草施加的光眼效果模板。 */
    MobEffectInstance getLightEyeEffect();
}