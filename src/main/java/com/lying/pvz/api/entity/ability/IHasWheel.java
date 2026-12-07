package com.lying.pvz.api.entity.ability;

import net.minecraft.world.entity.LivingEntity;

/**
 * 带车轮的实体（如冰车僵尸、投石车僵尸）。
 *
 * <p>由地刺类植物（{@code SpikeWeedEntity}）或饲料灌木（{@code FodderBushEntity}）
 * 通过本接口把"车轮被扎 / 被卡"的效果交给车轮实体自己实现，
 * 避免植物侧硬编码具体僵尸类型。
 */
public interface IHasWheel {

    /**
     * 被带尖刺 / 缠绕能力的植物作用。
     *
     * @param entity 施加作用的植物实体
     */
    void spikeWheelBy(LivingEntity entity);
}