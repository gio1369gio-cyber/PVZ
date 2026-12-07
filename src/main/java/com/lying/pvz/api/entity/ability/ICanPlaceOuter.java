package com.lying.pvz.api.entity.ability;

import com.lying.pvz.api.content.paz.IPlantType;

/**
 * 可承载外层植物的植物（南瓜壳、梯子、睡莲等套在别的植物外）。
 * 由 {@code PlantEntity} 实现，卡片侧调用见 {@code AbstractCardItem#tryOuter(...)}。
 *
 * <p>基类实现里 {@link #canPlaceOuter()} 等价于"当前外层槽为空"；
 * 卡片侧还会检查待放置类型带 {@code PlantTrait#OUTER} 且无升级来源，
 * 因此不会再形成"外层套外层"。{@code CobCannonEntity} 等特例覆写该判定。
 */
public interface ICanPlaceOuter {

    /** 当前是否可以放置外层植物（外层槽为空，特例可覆写）。 */
    boolean canPlaceOuter();

    /**
     * 放置外层植物：从类型取新的 {@code IPlantInfo}，绑定到宿主并记录阳光消耗。
     *
     * @param type    外层植物类型，必须带 {@code PlantTrait#OUTER}
     * @param sunCost 消耗的阳光（写入外层信息，部分外层植物会按比例返还）
     */
    void placeOuter(IPlantType type, int sunCost);

    /**
     * 移除外层植物。外层防御破碎、内层死亡、手动铲除时调用；
     * 基类实现还会清除附着的金属（梯子）。
     */
    void removeOuter();
}