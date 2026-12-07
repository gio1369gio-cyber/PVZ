package com.lying.pvz.api.entity.ability;

/**
 * 会枯萎的植物。枯萎 = 地形不匹配（水植物上岸、陆植物落水、
 * 放置方块被破坏）时持续掉血。由 {@code PlantEntity} 实现。
 *
 * <p>接口本身没有默认实现；{@code PlantEntity#shouldWilt()} 先检查
 * {@code isImmuneToWeak()}（可由 {@code PlantTrait#IMMUNE_TO_WILT} 或
 * {@code setImmuneToWeak(true)} 开启）与是否被骑乘，再按水/陆生条件判定。
 * 植物 tick 命中时按 {@code PLANT_WEAK_CD} 间隔造成最大生命 35% 的枯萎伤害。
 */
public interface ICanWilt {

    /** 当前是否应当枯萎。由植物 tick 周期调用。 */
    boolean shouldWilt();
}