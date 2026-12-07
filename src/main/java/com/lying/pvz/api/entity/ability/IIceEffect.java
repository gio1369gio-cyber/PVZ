package com.lying.pvz.api.entity.ability;

import net.minecraft.world.effect.MobEffectInstance;

import java.util.Optional;

/**
 * 冰系状态效果提供者。由寒冰射手、冬季西瓜、冰菇、冰生菜等植物实现。
 *
 * <p>返回的是效果模板（{@link MobEffectInstance}），调用方按需挂到
 * {@code ShotSpec.hitEffect(...)} 或爆炸 {@code DamageSource} 上；
 * 空 Optional 表示该植物不施加对应效果。
 */
public interface IIceEffect {

    /** 寒冷效果模板；通常减速或作为冰冻前置。 */
    Optional<MobEffectInstance> getColdEffect();

    /** 冰冻效果模板；空表示该植物只施加寒冷。 */
    Optional<MobEffectInstance> getFrozenEffect();
}